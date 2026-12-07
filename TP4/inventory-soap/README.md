# TP4 SOAP – Inventaire distribué

## Structure (projet Java)
```
src/main/java/inventory/Product.java
src/main/java/inventory/InventoryService.java
src/main/java/inventory/InventoryServiceImpl.java
src/main/java/inventory/InventoryServer.java
src/main/java/inventory/InventoryClient.java
php/client.php
```

## Prérequis
- **Java 8** : JAX-WS est inclus dans le JDK, rien à installer.
- **Java 11+** : JAX-WS n'est plus dans le JDK. Ajouter la bibliothèque (Maven) :
  ```xml
  <dependency>
    <groupId>com.sun.xml.ws</groupId>
    <artifactId>jaxws-rt</artifactId>
    <version>2.3.5</version>
  </dependency>
  ```
  (version 2.x = espace de noms `javax.*`, utilisé dans ce code).
- **PHP** avec l'extension `soap` (`extension=soap` dans php.ini).

## Exécution
1. Lancer le serveur : `InventoryServer` (classe avec `main`).
2. Vérifier le WSDL dans le navigateur : http://localhost:8080/inventory?wsdl
3. Lancer le client Java : `InventoryClient`.
4. Lancer le client PHP : `php client.php`.
5. Test de l'état partagé : ajouter un produit depuis PHP, puis choisir « 1 » dans le client Java.
