# Opens the test mailbox that receives the alerts: http://localhost:8025 (Ctrl+C to stop)
Write-Host 'Alert e-mails: http://localhost:8025   (Ctrl+C to stop)'
docker run --rm --init --name charity-mails -p 127.0.0.1:8025:8025 -v charity-toolbox:/root `
  --entrypoint kubectl charity-toolbox -n monitoring port-forward --address 0.0.0.0 svc/mailpit 8025:8025
