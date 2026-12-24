variable "project" {
  type    = string
  default = "charity"
}

variable "location" {
  description = "Azure region (student subscriptions only allow a few)"
  type        = string
}

variable "vm_size" {
  description = "8 GB of memory are needed for three environments and the monitoring"
  type        = string
  default     = "Standard_B2as_v2"
}

variable "admin_cidr" {
  description = "Only address allowed to use SSH"
  type        = string
}

variable "ssh_public_key" {
  type = string
}
