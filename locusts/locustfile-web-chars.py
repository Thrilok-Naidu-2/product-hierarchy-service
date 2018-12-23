from locust import HttpLocust, TaskSet, task
import json, random
import common_lib as lib

nodeIds = []

class WebTests(TaskSet):

    def on_start(self):
        self.product_hierarchy_chars_listing()

    @task(3)
    def product_hierarchy_chars_listing(self):
            response = lib.get_http_request(self.client, url="/api/producthierarchy/v1/characteristics/listing")
            if nodeIds.__len__() is 0:
                parsed_response = json.loads(response.content)
                for i in range(parsed_response["listing"]["size"]):
                    nodeIds.append(parsed_response["listing"]["content"][i]["nodeID"])

    @task(3)
    def characteristic_node_details(self):
            lib.get_http_request(self.client, url="/api/producthierarchy/v1/characteristics/" + random.choice(nodeIds), name="/api/producthierarchy/v1/characteristics/[NodeValue]")

class WebsiteUser(HttpLocust):
    task_set = WebTests
    # simulated user will wait between executing each task (in ms)
    min_wait = 3000
    max_wait = 5000

