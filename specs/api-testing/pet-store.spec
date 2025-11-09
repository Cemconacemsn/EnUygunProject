# Petstore API CRUD Operations


## Create Pet - Full Details

tags: api, petstore, create
* Create a record named "Lucky" in the "Dog" category with the status "available", photo "https://example.com/images/lucky1.jpg", and tags "101:GoldenRetriever"

## Get Pet by ID - Direct ID

tags: api, petstore, get

* "12" idli animal information

## Update Pet by ID

tags: api, petstore, update

* "12" update the "kuzey_updated" and "sold" of the animal


## Delete Pet by ID

tags: api, petstore, delete

* Delete the animal record with "12" IDs


## Negative Tests

### Create Pet - Negative Test

tags: api, petstore, negative, create

* Try to create pet without name field

### Get Pet - Negative Test

tags: api, petstore, negative, get

* Try to get pet with non-existent id "999999999"

### Update Pet - Negative Test

tags: api, petstore, negative, update

* Try to update pet with non-existent id "000000" name to "TestPet" and status to "sold"

### Delete Pet - Negative Test

tags: api, petstore, negative, delete

* Try to delete pet with non-existent id "999999999"