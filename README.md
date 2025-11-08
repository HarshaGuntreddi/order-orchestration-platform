# order-orchestration-platform

what this is

one flat repo that reads like a full blown order orchestration platform

not toy crud

domain driven design  
cqrs + saga  
reactive microservices  
event driven on kafka / rabbitmq  
redis for fast reads  
api gateway / bff in front  
and devsecops baked in

architecture sketch

- order command side
  - spring boot 3 + webflux
  - writes orders using aggregates
  - publishes events to kafka (and rabbit if needed)
  - saga orchestrator talks to payment / inventory
  - uses r2dbc / jdbc placeholder

- order query side
  - spring boot 3 + webflux
  - subscribes to events
  - builds read models in redis / postgres
  - pure query api, no commands

- api gateway / bff
  - spring cloud gateway style webflux gateway
  - routes /order, /orders, /inventory etc
  - oauth2/oidc introspection ready
  - adds correlation ids, rate limit hints

- infra / messaging
  - kafka for main domain events
  - rabbitmq example for integration style events
  - redis for cache + read models
  - k8s deploy target on aws eks
  - aws msk / rds / elasticache references

- devsecops
  - jenkins declarative pipeline
  - github actions shadow
  - sonarqube, fortify, black duck hooks
  - sbom + image scanning
  - signed docker images
  - helm + kustomize friendly
  - blue/green deploy skeleton + rollback
  - otel traces + prometheus metrics ready

all files are in this one folder so you can drop zip straight into github
