### First install fly
Navigate to concourse and download the right system version from the bottom right corner.
Make sure the fly binary is added to your /usr/bin path. You can then run fly commands in the terminal.

#### _For each micro app we need a version branch_
* version-webservice
* version-extractor
* version-dataextract
* version-flume
```bash
# From the master branch of the repo
git push origin master:version-webservice
git push origin master:version-extractor
git push origin master:version-dataextract
git push origin master:version-flume

```

### setting the concourse context

```bash
fly --target dachs login --team-name mainframe-services --concourse-url https://ci.dachs.dog
fly --target dachs sync
```


### Publishing the concourse pipeline

```bash
### from vars on command line for your laptop ; This will take your private key - so dont use this - only for test purposeß
# fly set-pipeline --target dachs --config pipeline-webservice.yml --pipeline producthierarchy-service-webservice --var "GIT_PRIVATE_KEY=$(cat ~/.ssh/id_rsa)" --var "producthierarchy" --non-interactive


## set webservice pipeline using credentials.yml - navigate to concourse directory
fly set-pipeline --target dachs \
--config pipeline-webservice.yml \
--pipeline producthierarchy-service-webservice \
--load-vars-from credentials.yml \
--load-vars-from params.yml \
--non-interactive

## destroy pipeline
fly destroy-pipeline -t dachs --pipeline producthierarchy-service-webservice

## unpause pipeline
fly unpause-pipeline -t dachs --pipeline producthierarchy-service-webservice

## make pipeline public in order to have icons on the root README
fly -t dachs expose-pipeline --pipeline producthierarchy-service-webservice
fly -t dachs expose-pipeline --pipeline producthierarchy-service-extractor
fly -t dachs expose-pipeline --pipeline producthierarchy-service-dataextract
fly -t dachs expose-pipeline --pipeline producthierarchy-service-flume

# extractor, flume, dataextract pipeline creation
fly set-pipeline --target dachs --config pipeline-extractor.yml --pipeline producthierarchy-service-extractor --load-vars-from credentials.yml --load-vars-from params.yml --non-interactive
fly set-pipeline --target dachs --config pipeline-dataextract.yml --pipeline producthierarchy-service-dataextract --load-vars-from credentials.yml --load-vars-from params.yml --non-interactive
fly set-pipeline --target dachs --config pipeline-flume.yml --pipeline producthierarchy-service-flume --load-vars-from credentials.yml --load-vars-from params.yml --non-interactive

```

### watching logs on the command line

```bash
fly -t tutuorial watch --job producthierarchy-service-webservice/check --build 1
```

### Logging into dachs

```bash

fly -t dachs login --team-name mainframe-services --concourse-url https://ci.dachs.dog

fly --target dachs login --team-name mainframe-services --concourse-url https://ci.dachs.dog/auth/github?team_name=mainframe-services&fly_local_port=54828

```

### watch jobs in command line

```bash
fly -t ${fly_target} watch -j main/job-publish
```