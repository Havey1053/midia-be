## Document Endpoint
- For Graphql: /graphiql
- For RESTful: 

## Run Docker infrastructure

```bash
docker-compose -f docker-compose.dev.yml up -d
```

## Stop Docker infrastructure

```bash
docker-compose -f docker-compose.dev.yml down
```

### Annotation Notes:

- `@DgraphNode` is used to mark a class as a Dgraph node.
- `@DgraphPredicate` is used to mark a field as a Dgraph predicate. Need to specify the correct predicate name in Dgraph
  schema. Dgraph will automatically generate the predicate name based on the request but we should define the predicate 
  in the schema first.