# Rapport final : projet DevOps

Application : plateforme de gestion d'actions caritatives (Spring Boot, MongoDB)
Dépôt : https://github.com/meddev20/gestion_charit-

## 1. Contexte et objectif

L'application existait déjà, mais elle était compilée et déployée à la main, sans test, sans supervision, et avec une clé d'API dans le code. Le projet met en place une chaîne complète, du commit à la supervision. Aucune fonctionnalité métier n'a été ajoutée.

## 2. Réalisation

L'architecture et les choix sont décrits dans [ARCHITECTURE.md](ARCHITECTURE.md), l'installation dans [INSTALLATION.md](INSTALLATION.md), et la démonstration pas à pas dans [DEMONSTRATION.md](DEMONSTRATION.md).

| Exigence | Réponse | Emplacement |
|---|---|---|
| CI-01 déclenchement | À chaque push et pull request sur `main` et `develop` | `.github/workflows/ci-cd.yml` |
| CI-02 tests et couverture | 18 tests JUnit, rapport JaCoCo | `src/test`, job `tests` |
| CI-03 qualité | CodeQL, SonarCloud en option | job `sast` |
| CI-04 image versionnée | `1.0.<numéro>-<commit>` sur GHCR | job `image` |
| CD-01 déploiement | Recette automatique, production validée à la main | `deploy.yml` |
| CD-02 rollback | Un clic, limité à 5 minutes | `rollback.yml` |
| IaC-01, 02 | Réseau, VM, disque | `infra/terraform` |
| IaC-03 | Rôles `common`, `k3s`, `platform` | `infra/ansible` |
| IaC-04, 05 | Modules, état distant verrouillé | `infra/terraform/versions.tf` |
| Cloud | Trois environnements, HPA, sondes | `k8s/` |
| Monitoring | Prometheus, Grafana, Loki, 4 alertes | `k8s/monitoring` |
| Sécurité | Gitleaks, Trivy, RBAC, politiques réseau, TLS | voir ARCHITECTURE.md |

## 3. Problèmes rencontrés

- **Clé Stripe dans l'historique Git :** retirée du code et remplacée par une variable d'environnement. Gitleaks l'a retrouvée dans le premier commit. L'exception est documentée dans `.gitleaksignore`.
- **Comptes de démonstration créés partout :** ils sont maintenant absents de la production.
- **Sessions en mémoire :** elles empêchaient d'utiliser plusieurs instances. Elles sont stockées dans MongoDB ; une connexion survit au redémarrage de l'application.
- **Version de Spring Boot ancienne :** passage de 3.2.5 à 3.5.16.
- **Pipeline bloqué par Trivy :** le scan de l'image a trouvé 9 failles critiques. Six, dans Tomcat, sont corrigées par la version 10.1.63. Trois, dans Spring MVC, ne sont corrigées que dans Spring 7 ; elles touchent des fonctions que l'application n'utilise pas et font l'objet d'une exception datée.

## 4. Résultats

| Mesure | Objectif | Résultat |
|---|---|---|
| Tests unitaires | tous réussis | 18 sur 18 |
| Couverture des lignes | - | 17 % |
| Création de l'environnement | une commande | 6,8 minutes, 10 ressources Azure |
| Relance de Terraform sans modification | aucun changement | 0 ajout, 0 modification, 0 suppression |
| Destruction puis recréation | une commande | non testée |
| Rollback (dev) | < 5 min | 17 s |
| Temps de réponse p95 (prod, 300 requêtes) | < 300 ms | 64 ms |
| Disponibilité (prod) | 99,5 % | 100 % sur 15 minutes seulement |
| Détection d'une panne (recette) | < 5 min | 99 s |
| Mise à l'échelle (recette) | automatique | 2e instance prête en 55 s |
| Alertes testées | 3 | 3 |

### Tests des alertes (24 et 25 décembre 2026)

| Alerte | Panne provoquée | E-mail reçu après |
|---|---|---|
| `ApplicationIndisponible` | Recette arrêtée (zéro instance) | 99 s |
| `TauxErreursEleve` | Erreurs 500 répétées en dev | 99 s |
| `TempsDeReponseEleve` | Version bridée à 20 % d'un processeur en dev, p95 à 3,3 s | 197 s |

Les e-mails arrivent dans une boîte de test (Mailpit) à l'intérieur du cluster. La quatrième alerte, `MemoireElevee`, n'a pas été testée. La disponibilité de production doit être suivie plus longtemps pour être significative. Les pannes volontaires expliquent les valeurs plus basses en recette.

La procédure complète, à refaire à la main, est dans le [guide de démonstration](DEMONSTRATION.md).

## 5. Améliorations possibles

Migrer vers Spring Boot 4, augmenter la couverture (les contrôleurs ne sont pas testés), sauvegarder MongoDB, ajouter un second serveur, chiffrer le trafic interne.

## 6. Utilisation d'un assistant IA

Une partie du code et de la documentation a été produite avec l'aide de Claude. Les commits concernés portent la mention `Co-Authored-By`.
