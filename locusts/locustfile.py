from locust import HttpLocust, TaskSet, task
import json, random
import common_lib as lib

productHierarchyList = []
nodeIds = []

class ProductHierarchy(object):
    nodeLevel = ""
    nodeValue = ""
    parents = []

class Parent(object):
    nodeLevel = ""
    nodeValue = ""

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

class WebTests(TaskSet):

    def on_start(self):
        self.product_hierarchy_listing()

    @task(3)
    def product_hierarchy_listing(self):
        response = lib.get_http_request(self.client, url="/api/producthierarchy/v1/listing")
        if productHierarchyList.__len__() is 0:
            parsed_response = json.loads(response.content)
            for i in range(parsed_response["listing"]["size"]):
                prodHierarchy = ProductHierarchy()
                prodHierarchy.nodeValue = parsed_response["listing"]["content"][i]["value"]
                nodeIds.append(parsed_response["listing"]["content"][i]["value"])
                prodHierarchy.nodeLevel = parsed_response["listing"]["content"][i]["level"]
                parsed_parent_response = parsed_response["listing"]["content"][i]["parents"]
                for j in range(len(parsed_parent_response)):
                    parent = Parent()
                    parent.nodeLevel = parsed_parent_response[j]["level"]
                    parent.nodeValue = parsed_parent_response[j]["value"]
                    prodHierarchy.parents.append(parent)
                productHierarchyList.append(prodHierarchy)

    @task(2)
    def parent_at_level_for_node(self):
        randomProdHierarchyObject = random.choice(productHierarchyList)
        randomParentObject = random.choice(randomProdHierarchyObject.parents)
        lib.get_http_request(self.client, url="/api/producthierarchy/v1/nodes/levels/" + randomProdHierarchyObject.nodeLevel + "/" + randomProdHierarchyObject.nodeValue + "/parents/levels/"+randomParentObject.nodeLevel, name="/api/producthierarchy/v1/nodes/levels/[nodeLevel]/[nodeValue]/parents/levels/[parentNodeLevel]")

    @task(2)
    def parents_at_level_for_nodes(self):
        randomProdHierarchyObject = random.choice(productHierarchyList)
        randomParentObject = random.choice(randomProdHierarchyObject.parents)
        # Since only level=08 objects are returned as part of Listing, child node level will always be 08
        lib.post_http_request(self.client, url="/api/producthierarchy/v1/nodes/levels/" + randomProdHierarchyObject.nodeLevel + "/parents/levels/" + randomParentObject.nodeLevel, data=json.dumps({"nodeIds": nodeIds}))

    @task(2)
    def child_at_level_for_node(self):
        randomProdHierarchyObject = random.choice(productHierarchyList)
        randomParentObject = random.choice(randomProdHierarchyObject.parents)
        # Since only level=08 objects are returned as part of Listing, child node level will always be 08
        lib.get_http_request(self.client, url="/api/producthierarchy/v1/nodes/levels/" + randomParentObject.nodeLevel + "/" + randomParentObject.nodeValue + "/children/levels/" + randomProdHierarchyObject.nodeLevel, name="/api/producthierarchy/v1/nodes/levels/[nodeLevel]/[nodeValue]/children/levels/[childNodeLevel]")

class WebsiteUser(HttpLocust):
    task_set = WebTests
    # simulated user will wait between executing each task (in ms)
    min_wait = 3000
    max_wait = 5000

class DataextractUser(HttpLocust):
    task_set = DexTests
    # simulated user will wait between executing each task (in ms)
    min_wait = 15000
    max_wait = 29000

