data "pagerduty_vendor" "newrelic" {
  name = "New Relic"
}

resource "pagerduty_service_integration" "newrelic-web" {
  name    = "Producthierarchy WebService New Relic Channel"
  service = pagerduty_service.producthierarchy-web.id
  vendor  = data.pagerduty_vendor.newrelic.id
}

resource "pagerduty_service_integration" "newrelic-ext" {
  name    = "Producthierarchy Extractor New Relic Channel"
  service = pagerduty_service.producthierarchy-ext.id
  vendor  = data.pagerduty_vendor.newrelic.id
}

resource "pagerduty_service_integration" "newrelic-dex" {
  name    = "Producthierarchy DataExtract New Relic Channel"
  service = pagerduty_service.producthierarchy-dex.id
  vendor  = data.pagerduty_vendor.newrelic.id
}

resource "pagerduty_service_integration" "newrelic-jms" {
  name    = "Producthierarchy JMSBridge New Relic Channel"
  service = pagerduty_service.producthierarchy-jms.id
  vendor  = data.pagerduty_vendor.newrelic.id
}
