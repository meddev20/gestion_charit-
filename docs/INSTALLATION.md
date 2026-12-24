# Guide d'installation

## Prérequis

Docker Desktop, Git et un abonnement Azure actif. Terraform, Ansible et Azure CLI sont fournis par une image Docker (`infra/toolbox`).

## 1. Créer l'infrastructure

```powershell
.\infra\infra.ps1 login
.\infra\infra.ps1 up
```

`login` affiche un code à saisir sur le site de Microsoft. `up` crée l'état distant verrouillé, le réseau, la VM et le disque, puis installe K3s et le monitoring.
La région par défaut est `swedencentral`, une des cinq autorisées par l'abonnement étudiant EMSI. Pour en changer : `.\infra\infra.ps1 up -Location polandcentral`.

Destruction complète : `.\infra\infra.ps1 down`. Recréation : `.\infra\infra.ps1 up`. L'adresse IP change : il faut alors refaire l'étape 2.

## 2. Relier GitHub au cluster

La commande `up` écrit quatre fichiers dans `infra/.out/`, ignoré par Git. Dans GitHub, **Settings** :

1. **Environments** : créer `dev`, `recette` et `prod`. Pour `prod`, cocher **Required reviewers** et se choisir.
2. Dans chaque environnement, ajouter le secret `KUBECONFIG_B64` avec le contenu de `KUBECONFIG_B64-<environnement>.txt`.
3. **Secrets and variables > Actions > Variables** : créer `BASE_DOMAIN` avec le contenu de `BASE_DOMAIN.txt`.
4. Après la première publication, rendre l'image publique : profil > **Packages** > `gestion-charite` > **Package settings** > **Change visibility**.

SonarCloud (facultatif) : secret `SONAR_TOKEN`, variables `SONAR_ORGANIZATION` et `SONAR_PROJECT_KEY`.

## 3. Déployer

- `git push` sur `develop` : déploiement en dev.
- Pull request puis fusion dans `main` : recette, puis production après validation dans l'onglet **Actions**.

| Service | Adresse |
|---|---|
| Recette | `https://recette.<BASE_DOMAIN>` |
| Production | `https://app.<BASE_DOMAIN>` |
| Grafana | `https://grafana.<BASE_DOMAIN>` |

## 4. Revenir en arrière

**Actions > Rollback > Run workflow**, choisir l'environnement. Un déploiement qui échoue revient aussi en arrière tout seul.

## Lancer l'application en local

MongoDB doit écouter sur le port 27017.

```powershell
.\mvnw.cmd spring-boot:run
```
