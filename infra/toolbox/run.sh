#!/usr/bin/env bash
# Usage: run.sh login | plan | up | down | configure | output
set -euo pipefail
cmd=${1:-help}
TF=/work/infra/terraform
OUT=/work/infra/.out
KEY=/root/.ssh/charity
export TF_DATA_DIR=/root/.terraform-charity
mkdir -p "$OUT" /root/.ssh

if [ "$cmd" = login ]; then exec az login --use-device-code; fi

ARM_SUBSCRIPTION_ID=$(az account show --query id -o tsv 2>/dev/null) || { echo "Connect first: .\\infra\\infra.ps1 login"; exit 1; }
export ARM_SUBSCRIPTION_ID
[ -f "$KEY" ] || ssh-keygen -q -t ed25519 -N "" -f "$KEY" -C charity
: "${LOCATION:=$(cat "$OUT/location" 2>/dev/null || echo swedencentral)}"
echo "$LOCATION" > "$OUT/location"
export TF_VAR_location=$LOCATION
[ -n "${VM_SIZE:-}" ] && export TF_VAR_vm_size=$VM_SIZE
TF_VAR_ssh_public_key=$(cat "$KEY.pub"); export TF_VAR_ssh_public_key
TF_VAR_admin_cidr="$(curl -fsS4 https://api.ipify.org)/32"; export TF_VAR_admin_cidr

state_backend() { # storage account for the remote, locked state
  local rg=rg-charity-tfstate sa
  sa="charitytf$(echo -n "$ARM_SUBSCRIPTION_ID" | sha256sum | cut -c1-12)"
  for p in Microsoft.Storage Microsoft.Network Microsoft.Compute; do az provider register -n "$p" --wait -o none; done
  if ! az storage account show -g "$rg" -n "$sa" -o none 2>/dev/null; then
    az group create -n "$rg" -l "$LOCATION" -o none
    az storage account create -g "$rg" -n "$sa" -l "$LOCATION" --sku Standard_LRS \
      --min-tls-version TLS1_2 --allow-blob-public-access false -o none
    az storage account blob-service-properties update -g "$rg" -n "$sa" --enable-versioning true -o none
  fi
  az storage container create --account-name "$sa" -n tfstate --auth-mode key -o none --only-show-errors
  terraform -chdir="$TF" init -input=false -reconfigure \
    -backend-config="resource_group_name=$rg" -backend-config="storage_account_name=$sa" \
    -backend-config="container_name=tfstate" -backend-config="key=charity.tfstate"
}

configure() {
  local ip domain extra=()
  if [ -f "$OUT/local.yml" ]; then extra=(-e "@$OUT/local.yml"); fi
  ip=$(terraform -chdir="$TF" output -raw public_ip)
  domain=$(terraform -chdir="$TF" output -raw base_domain)
  # A recreated machine has a new host key
  ssh-keygen -R "$ip" >/dev/null 2>&1 || true
  ansible-playbook -i "$ip," -u azureuser --private-key "$KEY" \
    -e "base_domain=$domain public_ip=$ip out_dir=$OUT" "${extra[@]}" /work/infra/ansible/site.yml
  # Administrator access through the Kubernetes API: works from any network, unlike SSH
  mkdir -p /root/.kube
  (umask 077; ssh -i "$KEY" "azureuser@$ip" 'sudo cat /etc/rancher/k3s/k3s.yaml' | sed "s/127.0.0.1/$ip/" > /root/.kube/config)
  echo "$domain" > "$OUT/BASE_DOMAIN.txt"
  echo; echo "Ready. BASE_DOMAIN = $domain"
}

case "$cmd" in
  plan)      state_backend; terraform -chdir="$TF" plan -input=false ;;
  up)        state_backend; terraform -chdir="$TF" apply -input=false -auto-approve; configure ;;
  configure) state_backend; configure ;;
  output)    state_backend >/dev/null; terraform -chdir="$TF" output ;;
  down)      state_backend; terraform -chdir="$TF" destroy -input=false -auto-approve ;;
  *)         echo "Usage: login | plan | up | down | configure | output"; exit 1 ;;
esac
