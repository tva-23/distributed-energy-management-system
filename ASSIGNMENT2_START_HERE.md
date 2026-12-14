# Assignment 2 - integrare peste Assignment 1

Acesta este proiectul **EMS_Assignment1** din arhiva utilizatorului, extins cu primele componente din Assignment 2.
**Nu** este un proiect independent. Auth, User, Device, Frontend, Traefik si baza MySQL initiala raman in proiect.

## Ce s-a adaugat
- `device-simulator/`: aplicatie Java standalone, producator JSON cu `timestamp`, `device_id`, `measurement_value`.
- `rabbitmq`: broker in Docker, coada `device.measurements`.
- `monitoring-service/`: Spring Boot, `@RabbitListener`, afisare JSON in consola, persistenta si agregare orara.
- `monitoring-db`: MySQL separat (volume propriu), fara modificarea bazei A1.
- `compose.yaml`: patru definitii/volume adaugate; restul serviciilor sunt pastrate.

## Pornire pe macOS
Din radacina proiectului:

```bash
cp .env.example .env
# Modifica .env cu valorile de la proiectul original (JWT_SECRET, INTERNAL_TOKEN,
# MYSQL_ROOT_PASSWORD, ADMIN_PASSWORD), daca ai deja date in volumele Docker.
docker compose up --build -d
# Vezi serviciile:
docker compose ps
```

Daca ai deja `.env` in proiectul initial, **copiaza acel fisier local** in acest director,
nu il publica pe GitLab. Arhiva noua exclude intentionat `.env` si `.git`.

Monitorizarea este pe reteaua Docker interna si nu expune un endpoint public in aceasta etapa;
nu sunt implementate inca restrictiile pe device per utilizator pentru grafice.

## Testarea simulatorului (se ruleaza pe Mac, in alt terminal)

```bash
cd device-simulator
mvn clean package
java -jar target/device-simulator-1.0.0.jar 1 2 12
```

Argumente: `deviceId`, `sleepSeconds`, `count`. Exemplul transmite 12 masuratori
simulate la fiecare 2 secunde reale, pentru 12 intervale consecutive a cate 10 minute.
Implicit se trimite la `localhost:5672`, pe care il publica RabbitMQ din Compose.
Pentru functionarea normala, foloseste `600` in loc de `2` pentru 10 minute reale.
ID-ul 1 este exemplu: in demo foloseste un ID real din baza `device_db`.

Verifica logurile:

```bash
docker compose logs -f monitoring-service
```

Trebuie sa vezi `RabbitMQ received` si `Saved device=...`.
Management RabbitMQ: http://localhost:15672 (ems / ems_dev_password).
In tabul `Queues`, cauta `device.measurements`.

Verifica agregatele orare direct din DB:

```bash
docker compose exec monitoring-db mysql -umonitoring -pmonitoring_dev_password monitoring_db -e   'SELECT * FROM hourly_consumption ORDER BY hour_start DESC;'
```

## Ce NU este gata in aceasta etapa
- Evenimente de sincronizare Users/Devices prin RabbitMQ.
- Graficul cu zi selectata din calendar si controlul accesului la dispozitive.
- Actualizarea diagramei de deployment si pregatirea predarii finale.

## Atentie
- Porturile RabbitMQ sunt accesibile doar din Mac (`127.0.0.1`), pentru demo local.
- Credentialele RabbitMQ si Monitoring DB sunt de **dezvoltare**; schimba-le inainte de productie.
- Nu folosi `docker compose down -v` daca vrei sa pastrezi datele persistate.
- Daca ai A1 deja pornit in acelasi proiect Docker, `docker compose up --build -d`
  va adauga containerele noi si poate reconstrui serviciile existente; nu sterge datele.
