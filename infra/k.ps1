# Runs kubectl on the cluster, from any network. Example: .\infra\k.ps1 -n recette get pods
# The administrator access stays in the Docker volume "charity-toolbox", outside the repository
docker run --rm -v charity-toolbox:/root --entrypoint bash charity-toolbox -c "kubectl $args"
exit $LASTEXITCODE
