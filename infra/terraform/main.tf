locals {
  tags = { project = var.project, managed_by = "terraform" }
}

resource "azurerm_resource_group" "main" {
  name     = "rg-${var.project}"
  location = var.location
  tags     = local.tags
}

module "network" {
  source              = "./modules/network"
  name                = var.project
  resource_group_name = azurerm_resource_group.main.name
  location            = var.location
  admin_cidr          = var.admin_cidr
  tags                = local.tags
}

module "vm" {
  source              = "./modules/vm"
  name                = var.project
  resource_group_name = azurerm_resource_group.main.name
  location            = var.location
  size                = var.vm_size
  subnet_id           = module.network.subnet_id
  public_ip_id        = module.network.public_ip_id
  ssh_public_key      = var.ssh_public_key
  tags                = local.tags
}

module "storage" {
  source              = "./modules/storage"
  name                = var.project
  resource_group_name = azurerm_resource_group.main.name
  location            = var.location
  vm_id               = module.vm.id
  tags                = local.tags
}
