# Architecture

```mermaid
flowchart LR
  dev[Développeur] -->|push / pull request| gh[GitHub]
  subgraph CI[GitHub Actions]
    t[Build, tests, couverture] --> img
    q[CodeQL / SonarCloud] --> img
    s[Gitleaks et Trivy] --> img[Image Docker + scan Trivy]
  end
  gh --> t & q & s
  img --> reg[(Registre GHCR)]
  img --> rec[Déploiement recette] --> ok{Validation manuelle} --> prod[Déploiement production]
  subgraph AZ[Azure, créé par Terraform et configuré par Ansible]
    subgraph K3S[Kubernetes K3s]
      ing[Ingress Traefik, TLS] --> a1[dev] & a2[recette] & a3[prod, 2 à 4 instances]
      a1 & a2 & a3 --> m[(Un MongoDB par environnement)]
      p[Prometheus] --> al[Alertmanager] --> mail[E-mail]
      p --> g[Grafana]
      l[Loki] --> g
    end
  end
  rec & prod --> K3S
  reg --> K3S
  user[Utilisateur] -->|HTTPS| ing
```

## Choix techniques

| Besoin | Choix | Raison |
|---|---|---|
| CI/CD | GitHub Actions | Intégré au dépôt, aucun serveur à maintenir |
| Qualité et SAST | CodeQL, SonarCloud en option | CodeQL fonctionne sans compte externe |
| Cloud | Une VM Azure | Compatible avec le crédit étudiant |
| Orchestration | K3s | Kubernetes complet, léger, adapté à un seul serveur |
| Logs | Loki et Alloy | Bien moins gourmand en mémoire qu'ELK |
| Noms de domaine | sslip.io | Un nom valide par environnement, sans achat |

## Environnements

| Branche | Environnement | Déploiement | Instances | Données de démonstration |
|---|---|---|---|---|
| `develop` | dev | automatique | 1 | oui |
| `main` | recette | automatique | 1 à 2 (HPA) | oui |
| `main` | prod | après validation manuelle | 2 à 4 (HPA) | non |

Chaque environnement a son namespace, sa base, ses secrets et son compte de déploiement.

## Sécurité

- **Code :** CodeQL, et Gitleaks sur tout l'historique Git.
- **Build :** Trivy sur les dépendances, l'image et les fichiers d'infrastructure. Une faille critique corrigeable bloque le pipeline.
- **Déploiement :** mots de passe aléatoires générés sur le serveur, stockés dans des secrets Kubernetes chiffrés au repos.
- **Exécution :** conteneurs non root en lecture seule, RBAC par environnement, politiques réseau « tout refuser par défaut », TLS.
- **Réseau :** SSH limité à l'adresse de l'administrateur et utilisé seulement pour l'installation ; l'administration courante passe par l'API Kubernetes. L'API Kubernetes (6443) reste publique, car les adresses de GitHub Actions changent ; chaque compte est limité à son namespace et ne peut pas lire les secrets par l'API. Il peut toutefois modifier les déploiements de son environnement.

## Limites connues

- Trois failles critiques de Spring MVC sont acceptées jusqu'au 31/01/2027 dans `.trivyignore`. Elles concernent XSLT et les Server-Sent Events, que l'application n'utilise pas. La correction demande de migrer vers Spring Boot 4.
- Un seul serveur : une panne de la VM arrête tous les environnements.
- MongoDB a une seule instance et n'est pas sauvegardé automatiquement.
- Le trafic entre l'application et MongoDB, interne au cluster, n'est pas chiffré.
