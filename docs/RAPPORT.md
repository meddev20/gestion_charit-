# Rapport final : projet DevOps

Application : plateforme de gestion d'actions caritatives (Spring Boot, MongoDB)
Dépôt : https://github.com/meddev20/gestion_charit-

## 1. Contexte et objectif

L'application existait déjà, mais elle était compilée et déployée à la main, sans test, sans supervision, et avec une clé d'API dans le code. Le projet met en place une chaîne complète, du commit à la supervision. Aucune fonctionnalité métier n'a été ajoutée.

## 2. Réalisation

L'architecture et les choix sont décrits dans [ARCHITECTURE.md](ARCHITECTURE.md), l'installation dans [INSTALLATION.md](INSTALLATION.md).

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
| Recréation de l'environnement | une commande | _à compléter_ |
| Rollback | < 5 min | _à compléter_ |
| Temps de réponse p95 | < 300 ms | _à compléter_ |
| Disponibilité | 99,5 % | _à compléter_ |
| Détection d'une panne | < 5 min | _à compléter_ |
| Alertes testées | 3 | _à compléter_ |

## 5. Améliorations possibles

Migrer vers Spring Boot 4, augmenter la couverture (les contrôleurs ne sont pas testés), sauvegarder MongoDB, ajouter un second serveur, chiffrer le trafic interne.

## 6. Utilisation d'un assistant IA

Une partie du code et de la documentation a été produite avec l'aide de Claude. Les commits concernés portent la mention `Co-Authored-By`.
