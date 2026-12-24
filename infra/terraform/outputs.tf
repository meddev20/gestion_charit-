output "public_ip" {
  value = module.network.public_ip
}

output "base_domain" {
  description = "sslip.io turns any name containing an IP into that IP: no domain to buy"
  value       = "${module.network.public_ip}.sslip.io"
}

output "admin_username" {
  value = module.vm.admin_username
}
