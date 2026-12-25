# Guide de démonstration

Chaque étape indique la commande, son rôle, le résultat attendu et une phrase à dire. Durée : environ 20 minutes. Si le temps manque, faire les étapes 1, 2, 4 et 6.

| Site | Adresse |
|---|---|
| Production | https://app.4.223.116.229.sslip.io |
| Recette | https://recette.4.223.116.229.sslip.io |
| Développement | https://dev.4.223.116.229.sslip.io |
| Grafana | https://grafana.4.223.116.229.sslip.io |
| Pipeline | https://github.com/meddev20/gestion_charit-/actions |

> Les pannes se simulent en **dev** ou en **recette**, jamais en production.

## Où taper les commandes ?

**Toutes les commandes se tapent sur mon ordinateur, dans PowerShell**, dans le dossier `Desktop\gestion_charite`. Il n'y a rien à taper sur le site d'Azure.

```mermaid
flowchart LR
  pc["Mon ordinateur : PowerShell, k.ps1"] -->|API Kubernetes, port 6443, TLS| k["Serveur Azure : cluster K3s"]
  nav["Mon navigateur"] -->|HTTPS| k
  gh["GitHub Actions"] -->|API Kubernetes, port 6443, TLS| k
```

| Je veux... | Où | Ce qui se passe |
|---|---|---|
| Lancer une commande `.\infra\k.ps1 ...` | PowerShell, sur mon ordinateur | La commande s'exécute sur le cluster, dans Azure |
| Envoyer du trafic avec `curl.exe` | PowerShell, sur mon ordinateur | Les requêtes arrivent au site hébergé dans Azure |
| Lire les alertes | http://localhost:8025, sur mon ordinateur | `mails.ps1` relie cette page à la boîte du cluster |
| Voir les graphiques | Grafana, dans le navigateur | Grafana tourne dans Azure |
| Voir le pipeline, approuver, faire un rollback | GitHub, dans le navigateur | GitHub envoie les ordres au cluster |
| Montrer le serveur créé par Terraform | https://portal.azure.com > Groupes de ressources > `rg-charity` | Consultation seulement, ne rien modifier |

- **À dire :** « Je tape les commandes sur mon PC, mais l'application tourne dans Azure. `kubectl` envoie mes ordres à l'API du cluster. »

## Avant de commencer (10 minutes avant)

Démarrer Docker Desktop, puis ouvrir PowerShell :

```powershell
cd "$HOME\Desktop\gestion_charite"
Set-ExecutionPolicy -Scope Process Bypass
.\infra\k.ps1 get nodes
```

- **Rôle :** `cd` entre dans le projet. La deuxième ligne autorise nos scripts dans cette fenêtre seulement. `k.ps1` envoie une commande `kubectl` au cluster Azure par son API, chiffrée en TLS.
- **Attendu :** `vm-charity   Ready`.
- **Réseau :** ces commandes fonctionnent depuis n'importe quel réseau, sans lien avec l'adresse IP de la maison. Si le réseau de l'école bloque le port 6443, utiliser le partage de connexion du téléphone.

Copier le mot de passe Grafana (rien ne s'affiche, c'est normal), puis se connecter avec `admin` et Ctrl+V :

```powershell
.\infra\k.ps1 -n monitoring get secret grafana-admin -o "jsonpath='{.data.password}' | base64 -d" | Set-Clipboard
```

Dans une **deuxième** fenêtre PowerShell, ouvrir la boîte qui reçoit les alertes, puis aller sur http://localhost:8025 :

```powershell
cd "$HOME\Desktop\gestion_charite"
Set-ExecutionPolicy -Scope Process Bypass
.\infra\mails.ps1
```

- **Rôle :** la boîte Mailpit n'est pas exposée sur Internet. Le script crée un tunnel chiffré vers elle, à travers l'API Kubernetes.

## 1. Présenter l'infrastructure (2 min)

Dans PowerShell, sur mon ordinateur :

```powershell
.\infra\k.ps1 get pods -A
```

- **Rôle :** liste tous les conteneurs du cluster.
- **Attendu :** les namespaces `dev`, `recette`, `prod` et `monitoring`. Deux instances `charity-app` en `prod`.
- **À montrer dans le portail Azure :** le groupe de ressources `rg-charity` (serveur, disques, adresse IP, réseau).
- **À montrer dans le code :** `infra/terraform/main.tf` (réseau, VM, disque) et `infra/ansible/site.yml` (configuration).
- **À dire :** « Terraform crée les ressources Azure, puis Ansible installe Kubernetes et le monitoring. Une seule commande fait tout, en environ 7 minutes. »

## 2. Montrer le pipeline CI/CD (3 min)

Dans l'onglet **Actions**, ouvrir la dernière exécution sur `main`.

| Étape | Explication |
|---|---|
| Build, unit tests, coverage | Compile, lance les 18 tests, mesure la couverture |
| CodeQL | Cherche des défauts et des failles dans le code |
| Secrets, dependencies and IaC scan | Cherche des mots de passe dans tout l'historique Git et des erreurs de configuration |
| Build, scan and publish the image | Construit l'image Docker, la scanne, puis la publie avec un numéro de version |
| Deploy to recette | Déploiement automatique |
| Deploy to production | Attend une validation manuelle |

- **À montrer aussi :** l'[exécution bloquée](https://github.com/meddev20/gestion_charit-/actions/runs/51679174856).
- **À dire :** « Ici, Trivy a trouvé des failles critiques. Le pipeline s'est arrêté et l'image n'a pas été publiée. »

## 3. Déployer un changement en direct (5 min, facultatif)

Modifier une ligne du `README.md`, puis :

```powershell
git switch develop
git add README.md
git commit -m "docs: démonstration du pipeline"
git push origin develop
```

- **Rôle :** `git push` envoie le changement à GitHub, ce qui lance le pipeline.
- **Attendu :** une nouvelle exécution dans **Actions**, puis un déploiement en `dev`.
- **À dire :** « Aucune étape manuelle : le push suffit. Pour la production, il faut une pull request, puis mon approbation. »

## 4. Alerte 1 : application arrêtée (3 min)

Provoquer la panne en recette, depuis PowerShell sur mon ordinateur :

```powershell
.\infra\k.ps1 -n recette scale deployment/charity-app --replicas=0
```

- **Rôle :** demande zéro instance. C'est une panne complète.
- **Attendu :** le site de recette ne répond plus. Dans Grafana (environnement `recette`), « Instances disponibles » passe à 0. L'e-mail `[FIRING:1] ApplicationIndisponible` arrive après environ **1 min 40** (99 s mesurées).
- **Pourquoi ce délai :** la règle attend 1 minute pour ignorer les coupures très brèves.

Réparer :

```powershell
.\infra\k.ps1 -n recette scale deployment/charity-app --replicas=1
```

- **Attendu :** le site revient, puis un e-mail `[RESOLVED]` arrive.
- **À dire :** « L'objectif est une détection en moins de 5 minutes. Nous sommes sous 2 minutes. »

## 5. Alerte 2 : trop d'erreurs (3 min)

```powershell
1..150 | ForEach-Object { curl.exe -s -o NUL -w "%{http_code} " https://dev.4.223.116.229.sslip.io/actions/999999; Start-Sleep 1 }
```

- **Rôle :** demande 150 fois une action caritative qui n'existe pas. L'application répond par une erreur 500.
- **Attendu :** une suite de `500`. Dans Grafana (environnement `dev`), le taux d'erreurs monte. L'e-mail `TauxErreursEleve` arrive en 2 minutes environ. Ctrl+C arrête la commande.
- **Où :** PowerShell, sur mon ordinateur. Le PC joue le rôle des utilisateurs.
- **À dire :** « L'alerte part quand plus de 5 % des requêtes échouent pendant une minute. »

## 6. Mise à l'échelle automatique (3 min)

```powershell
curl.exe -s -Z --parallel-max 50 -o NUL "https://recette.4.223.116.229.sslip.io/?n=[1-20000]"
```

- **Rôle :** envoie 20 000 requêtes, 50 à la fois.

Pendant ce temps, dans une autre fenêtre :

```powershell
.\infra\k.ps1 -n recette get hpa
```

- **Attendu :** le CPU dépasse 300m et `REPLICAS` passe de 1 à 2 en une minute environ (55 s mesurées). Le temps de réponse redescend. Ctrl+C arrête la charge ; l'instance en trop disparaît après quelques minutes.
- **À dire :** « Le HPA ajoute une instance quand le processeur est trop chargé, puis la retire. »

## 7. Alerte 3 et rollback : une mauvaise version (6 min)

Simuler une version trop lente en dev, depuis PowerShell sur mon ordinateur :

```powershell
.\infra\k.ps1 -n dev set resources deployment/charity-app -c app "--limits=cpu=200m,memory=640Mi"
.\infra\k.ps1 -n dev rollout status deployment/charity-app
```

- **Rôle :** limite l'application à 20 % d'un processeur. Kubernetes crée une nouvelle révision. La deuxième commande attend qu'elle soit prête ; c'est long, car cette version démarre lentement.

Envoyer du trafic :

```powershell
curl.exe -s -Z --parallel-max 12 -o NUL "https://dev.4.223.116.229.sslip.io/?n=[1-20000]"
```

- **Attendu :** « Temps de réponse p95 » dépasse 300 ms, puis l'e-mail `TempsDeReponseEleve` arrive après environ **3 min 20** de trafic (197 s mesurées).

Arrêter avec Ctrl+C, puis revenir à la version précédente :

```powershell
.\infra\k.ps1 -n dev rollout history deployment/charity-app
.\infra\k.ps1 -n dev rollout undo deployment/charity-app
.\infra\k.ps1 -n dev rollout status deployment/charity-app
```

- **Rôle :** `history` liste les versions, `undo` remet la précédente, `status` attend la fin.
- **Attendu :** `successfully rolled out`. Durée mesurée : **17 secondes**, pour un objectif de 5 minutes.
- **À dire :** « Kubernetes démarre l'ancienne version avant d'arrêter la mauvaise : il n'y a pas de coupure. »

**Rollback en un clic :** GitHub > **Actions** > **Rollback** > **Run workflow**, puis choisir l'environnement. Il faut au moins deux versions déployées dans cet environnement. `prod` demande une approbation.

## 8. Logs centralisés (1 min)

Dans Grafana, en bas du tableau de bord, ouvrir « Logs de l'application ».

- **À dire :** « Alloy collecte les logs de tous les conteneurs, Loki les stocke, Grafana les affiche. Je n'ai pas besoin de me connecter au serveur. »

## 9. Sécurité (2 min)

```powershell
.\infra\k.ps1 auth can-i get secrets -n prod --as system:serviceaccount:cicd:deployer-recette
.\infra\k.ps1 auth can-i create deployments -n recette --as system:serviceaccount:cicd:deployer-recette
.\infra\k.ps1 -n prod get networkpolicies
```

- **Rôle :** demande ce que le compte de déploiement de recette a le droit de faire, puis liste les règles réseau.
- **Attendu :** `no`, puis `yes`, puis quatre règles, dont `default-deny`.
- **À dire :** « C'est le moindre privilège : la clé de recette ne peut ni toucher la production, ni lire ses secrets. »

## Après la démonstration

Vérifier que tout est revenu à la normale :

```powershell
.\infra\k.ps1 get deployments -A
```

Après la notation, supprimer le serveur pour ne plus consommer le crédit. **Cette commande efface le site et ses données :**

```powershell
.\infra\infra.ps1 down
```

## Questions probables

| Question | Réponse courte |
|---|---|
| Pourquoi K3s et pas AKS ? | C'est un Kubernetes complet mais léger ; une seule VM suffit et coûte moins cher. |
| Où sont les mots de passe ? | Générés sur le serveur et stockés dans des secrets Kubernetes, jamais dans Git. |
| Pourquoi un état Terraform distant ? | Il est sauvegardé et verrouillé : deux exécutions ne peuvent pas se gêner. |
| Pourquoi pas 100 % de disponibilité en recette ? | Les pannes ont été provoquées pour tester les alertes. |
| Les alertes arrivent où ? | Dans une boîte de test du cluster. Une vraie adresse se configure dans `infra/.out/local.yml`. |
| Quelles limites ? | Un seul serveur, pas de sauvegarde automatique de MongoDB, 17 % de couverture de tests. |
| Quel rôle a joué l'IA ? | Claude a aidé à produire le code et la documentation ; c'est indiqué dans le rapport et les commits. |
