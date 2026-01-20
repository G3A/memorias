#Para hacer backup de la base de datos postgres en docker

docker exec postgres_postgres_1 pg_dumpall -U postgres > d:/postgres_postgres_1.sql


docker exec -it postgres_postgres_1 psql -U postgres
 psql (14.1 (Debian 14.1-1.pgdg110+1))
 Type "help" for help.

postgres=# \l
                                 List of databases
   Name    |  Owner   | Encoding |  Collate   |   Ctype    |   Access privileges
-----------+----------+----------+------------+------------+-----------------------
 postgres  | postgres | UTF8     | en_US.utf8 | en_US.utf8 |
 template0 | postgres | UTF8     | en_US.utf8 | en_US.utf8 | =c/postgres          +
           |          |          |            |            | postgres=CTc/postgres
 template1 | postgres | UTF8     | en_US.utf8 | en_US.utf8 | =c/postgres          +
           |          |          |            |            | postgres=CTc/postgres
(3 rows)

postgres=# \q

# Para borrar base de datos postgres en docker
docker exec -it postgres_postgres_1 dropdb -U postgres postgres

docker exec -it postgres_postgres_1 psql -U postgres template1
psql (14.1 (Debian 14.1-1.pgdg110+1))
Type "help" for help.

template1=# \l
                                 List of databases
   Name    |  Owner   | Encoding |  Collate   |   Ctype    |   Access privileges
-----------+----------+----------+------------+------------+-----------------------
 template0 | postgres | UTF8     | en_US.utf8 | en_US.utf8 | =c/postgres          +
           |          |          |            |            | postgres=CTc/postgres
 template1 | postgres | UTF8     | en_US.utf8 | en_US.utf8 | =c/postgres          +
           |          |          |            |            | postgres=CTc/postgres
(2 rows)

template1=# \q


# Crear base de datos para poder restaurar el backup en docker

docker exec -it postgres_postgres_1 createdb -U postgres postgres

## Me puedo volver a loguear en la base de datos postgres desde docker

docker exec -it postgres_postgres_1 createdb -U postgres postgres

psql (14.1 (Debian 14.1-1.pgdg110+1))
Type "help" for help.

postgres=# \l
                                 List of databases
   Name    |  Owner   | Encoding |  Collate   |   Ctype    |   Access privileges
-----------+----------+----------+------------+------------+-----------------------
 postgres  | postgres | UTF8     | en_US.utf8 | en_US.utf8 |
 template0 | postgres | UTF8     | en_US.utf8 | en_US.utf8 | =c/postgres          +
           |          |          |            |            | postgres=CTc/postgres
 template1 | postgres | UTF8     | en_US.utf8 | en_US.utf8 | =c/postgres          +
           |          |          |            |            | postgres=CTc/postgres
(3 rows)

postgres=# \dt
Did not find any relations.
postgres=# \q

# Restaurar el backup en la base de datos postgres previamente creada.

cat d:\postgres_postgres_1.sql | docker exec -i postgres_postgres_1 psql -U postgres

psql (14.1 (Debian 14.1-1.pgdg110+1))
Type "help" for help.

postgres=# \dt
                  List of relations
 Schema |          Name           | Type  |  Owner
--------+-------------------------+-------+----------
 public | act_ge_bytearray        | table | postgres
 public | act_ge_property         | table | postgres
 public | act_ge_schema_log       | table | postgres
 public | act_hi_actinst          | table | postgres
 public | act_hi_attachment       | table | postgres
 public | act_hi_batch            | table | postgres
 public | act_hi_caseactinst      | table | postgres
 public | act_hi_caseinst         | table | postgres
 public | act_hi_comment          | table | postgres
 public | act_hi_dec_in           | table | postgres
 public | act_hi_dec_out          | table | postgres
 public | act_hi_decinst          | table | postgres
 public | act_hi_detail           | table | postgres
 public | act_hi_ext_task_log     | table | postgres
 public | act_hi_identitylink     | table | postgres
 public | act_hi_incident         | table | postgres
 public | act_hi_job_log          | table | postgres
 public | act_hi_op_log           | table | postgres
 public | act_hi_procinst         | table | postgres
 public | act_hi_taskinst         | table | postgres
 public | act_hi_varinst          | table | postgres
 public | act_id_group            | table | postgres
 public | act_id_info             | table | postgres
 public | act_id_membership       | table | postgres
 public | act_id_tenant           | table | postgres
 public | act_id_tenant_member    | table | postgres
--More--