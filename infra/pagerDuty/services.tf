
data "pagerduty_escalation_policy" "escalation_policy" {
  name = "ES Escalation Policy"
}

resource "pagerduty_service" "producthierarchy-web" {
  name                    = var.producthierarchy-web-service
  description             = "A restful web app written in Spring Boot for exposing producthierarchy domain and deployed in k8s"
  acknowledgement_timeout = 400
  escalation_policy       = data.pagerduty_escalation_policy.escalation_policy.id
  alert_creation          = "create_alerts_and_incidents"
  alert_grouping          = "time"
  alert_grouping_timeout  = 10
  incident_urgency_rule {
    type    = "constant"
    urgency = "severity_based"
  }
}

resource "pagerduty_service" "producthierarchy-web-chars" {
  name                    = var.producthierarchy-web-chars-service
  description             = "A restful web app written in Spring Boot for exposing producthierarchy domain and deployed in k8s"
  acknowledgement_timeout = 400
  escalation_policy       = data.pagerduty_escalation_policy.escalation_policy.id
  alert_creation          = "create_alerts_and_incidents"
  alert_grouping          = "time"
  alert_grouping_timeout  = 10
  incident_urgency_rule {
    type    = "constant"
    urgency = "severity_based"
  }
}

resource "pagerduty_service" "producthierarchy-dex" {
  name                    = var.producthierarchy-dex-service
  description             = "A restful web app for producthierarchy domain deployed in k8s to push filtered database dumps to blobstorage"
  acknowledgement_timeout = 600
  escalation_policy       = data.pagerduty_escalation_policy.escalation_policy.id
  alert_creation          = "create_alerts_and_incidents"
  alert_grouping          = "time"
  alert_grouping_timeout  = 10
  incident_urgency_rule {
    type    = "constant"
    urgency = "severity_based"
  }
}


resource "pagerduty_service" "producthierarchy-ext" {
  name                    = var.producthierarchy-ext-service
  description             = "A Spring Boot Kafka consumer to enrich and transform producthierarchy domain data from SAP with MongoAtlas as backend. Deployed in k8s"
  acknowledgement_timeout = 600
  escalation_policy       = data.pagerduty_escalation_policy.escalation_policy.id
  alert_creation          = "create_alerts_and_incidents"
  alert_grouping          = "time"
  alert_grouping_timeout  = 10
  incident_urgency_rule {
    type    = "constant"
    urgency = "severity_based"
  }
}

resource "pagerduty_service" "producthierarchy-ext-chars" {
  name                    = var.producthierarchy-ext-chars-service
  description             = "A Spring Boot Kafka consumer to enrich and transform producthierarchy domain data from SAP with MongoAtlas as backend. Deployed in k8s"
  acknowledgement_timeout = 600
  escalation_policy       = data.pagerduty_escalation_policy.escalation_policy.id
  alert_creation          = "create_alerts_and_incidents"
  alert_grouping          = "time"
  alert_grouping_timeout  = 10
  incident_urgency_rule {
    type    = "constant"
    urgency = "severity_based"
  }
}

resource "pagerduty_service" "producthierarchy-jms" {
  name                    = var.producthierarchy-jms-service
  description             = "A dumb bridge between a MQ queue (refer dependentService) and a kafka topic"
  acknowledgement_timeout = 600
  escalation_policy       = data.pagerduty_escalation_policy.escalation_policy.id
  alert_creation          = "create_alerts_and_incidents"
  alert_grouping          = "time"
  alert_grouping_timeout  = 10
  incident_urgency_rule {
    type    = "constant"
    urgency = "severity_based"
  }
}


data "pagerduty_business_service" "es-business-service" {
  name = "Enterprise Services"
}

// ext -> web
resource "pagerduty_service_dependency" "producthierarchy" {
  dependency {
    dependent_service {
      id   = pagerduty_service.producthierarchy-web.id
      type = "service"
    }
    supporting_service {
      id   = pagerduty_service.producthierarchy-ext.id
      type = "service"
    }
  }
}

// ext -> web
resource "pagerduty_service_dependency" "serving_producthierarchy_dex" {
  dependency {
    dependent_service {
      id   = pagerduty_service.producthierarchy-dex.id
      type = "service"
    }
    supporting_service {
      id   = pagerduty_service.producthierarchy-ext.id
      type = "service"
    }
  }
}

// ext -> web
resource "pagerduty_service_dependency" "serving_producthierarchy_ext-char" {
  dependency {
    dependent_service {
      id   = pagerduty_service.producthierarchy-web.id
      type = "service"
    }
    supporting_service {
      id   = pagerduty_service.producthierarchy-ext-chars.id
      type = "service"
    }
  }
}

// ext -> jms bridge
resource "pagerduty_service_dependency" "serving_producthierarchy_ext" {
  dependency {
    dependent_service {
      id   = pagerduty_service.producthierarchy-ext.id
      type = "service"
    }
    supporting_service {
      id   = pagerduty_service.producthierarchy-jms.id
      type = "service"
    }
  }
}

// dex -> end-consumers
resource "pagerduty_service_dependency" "serving_end_consumers_01" {
  dependency {
    dependent_service {
      id   = data.pagerduty_business_service.es-business-service.id
      type = "business_service"
    }
    supporting_service {
      id   = pagerduty_service.producthierarchy-dex.id
      type = "service"
    }
  }
}

// web -> end-consumers
resource "pagerduty_service_dependency" "serving_end_consumers_02" {
  dependency {
    dependent_service {
      id   = data.pagerduty_business_service.es-business-service.id
      type = "business_service"
    }
    supporting_service {
      id   = pagerduty_service.producthierarchy-web.id
      type = "service"
    }
  }
}

// web-chars -> end-consumers
resource "pagerduty_service_dependency" "serving_end_consumers_03" {
  dependency {
    dependent_service {
      id   = data.pagerduty_business_service.es-business-service.id
      type = "business_service"
    }
    supporting_service {
      id   = pagerduty_service.producthierarchy-web-chars.id
      type = "service"
    }
  }
}
