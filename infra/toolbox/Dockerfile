# Terraform, Ansible and the Azure CLI: nothing to install on the PC except Docker
FROM hashicorp/terraform:1.17.3 AS terraform
FROM registry.k8s.io/kubectl:v1.37.4 AS kubectl

FROM python:3.13-slim
RUN apt-get update && apt-get install -y --no-install-recommends openssh-client curl ca-certificates \
    && rm -rf /var/lib/apt/lists/* \
    && pip install --no-cache-dir azure-cli ansible-core \
    && ansible-galaxy collection install -p /usr/share/ansible/collections ansible.posix community.general
COPY --from=terraform /bin/terraform /usr/local/bin/terraform
COPY --from=kubectl /bin/kubectl /usr/local/bin/kubectl
ENV ANSIBLE_CONFIG=/work/infra/ansible/ansible.cfg
WORKDIR /work/infra
ENTRYPOINT ["bash", "/work/infra/toolbox/run.sh"]
