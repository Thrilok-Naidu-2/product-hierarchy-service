from locust import HttpLocust, TaskSet, task
import json, random
import common_lib as lib


class DexTests(TaskSet):

    @task(1)
    def product_hierarchy_dataextract(self):
        lib.get_http_request(self.client, url="/api/producthierarchy/v1/dataextract")

    @task(1)
    def product_hierarchy_treeview(self):
        lib.get_http_request(self.client, url="/api/producthierarchy/v1/dataextract/treeview")

    @task(1)
    def product_hierarchy_chars_dataextract(self):
        lib.get_http_request(self.client, url="/api/producthierarchy/v1/characteristics/dataextract")


class DataextractUser(HttpLocust):
    task_set = DexTests
    # simulated user will wait between executing each task (in ms)
    min_wait = 15000
    max_wait = 29000

