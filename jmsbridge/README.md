
steps for deployment

1) Steps to pass the property variables to change the default properties i.e mq properties and kafka properties (if needed)

a) go to deployment.yaml in helm folder

b) you can see the below line in deployment yaml
  env:
    - name: JAVA_OPTS
    value: -Dspring.profiles.active={{ .Values.profile }} -Dmq.queue=MS_AZ.PRODHIER_CDF_I160.ERQ -Dsink.type=blob -Dblob.containerName=I160 -Xmx{{ .Values.jvm }} -Xms{{ .Values.jvm }}

change the environment variables in the above line


2) Get the latest version of the jmsbridge and update the docker file of the service jmsbridge

please do the deployment again either thru command prompt or concourse