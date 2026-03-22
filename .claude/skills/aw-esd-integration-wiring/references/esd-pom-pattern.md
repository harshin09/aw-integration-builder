# ESD pom.xml Updates

## 1. Add TPS Client Dependency

In `esd-app/pom.xml`, add the TPS-generated client JAR:

```xml
<dependency>
    <groupId>com.atomicwork.thirdpartyappintegration</groupId>
    <artifactId>tps-{service}-client</artifactId>
    <version>1.0.1</version>
</dependency>
```

This gives ESD access to the auto-generated API client classes (e.g., `ContactsApi`, `MeetingsApi`) that call TPS.

## 2. Add OpenAPI Generator Execution

In `esd-app/pom.xml`, inside the `openapi-generator-maven-plugin` `<executions>` block, add:

```xml
<execution>
    <id>{service}-server-atomic-app-integration</id>
    <goals>
        <goal>generate</goal>
    </goals>
    <configuration>
        <inputSpec>${project.basedir}/src/main/resources/openapi/v1/appIntegrations/management/{service}-server.yaml</inputSpec>
        <generatorName>spring</generatorName>
        <packageName>com.atomicwork.esd.integration.{service}</packageName>
        <apiPackage>com.atomicwork.esd.integration.{service}.controllerinterfaces</apiPackage>
        <modelPackage>com.atomicwork.esd.integration.{service}.dto</modelPackage>
        <configOptions>
            <useJakartaEe>true</useJakartaEe>
            <dateLibrary>java8</dateLibrary>
            <interfaceOnly>true</interfaceOnly>
            <serializableModel>true</serializableModel>
        </configOptions>
    </configuration>
</execution>
```

## Key Rules

- The `<id>` must be unique across all executions
- `apiPackage` generates the controller interface the controller implements
- `modelPackage` generates the DTO classes
- `interfaceOnly=true` — only generates interfaces, not implementations
- The TPS client version must match what TPS published — check TPS's build output
