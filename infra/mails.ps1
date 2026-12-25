# Opens the test mailbox that receives the alerts: http://localhost:8025 (Ctrl+C to stop)
$ip = (Get-Content "$PSScriptRoot\.out\BASE_DOMAIN.txt" -Raw).Trim() -replace '\.sslip\.io$', ''
Write-Host 'Alert e-mails: http://localhost:8025   (Ctrl+C to stop)'
docker run --rm --init --name charity-mails -p 127.0.0.1:8025:8025 -v charity-toolbox:/root --entrypoint ssh charity-toolbox `
  -i /root/.ssh/charity -o ExitOnForwardFailure=yes -L 0.0.0.0:8025:127.0.0.1:18025 "azureuser@$ip" `
  'sudo timeout 3600 k3s kubectl -n monitoring port-forward svc/mailpit 18025:8025'
