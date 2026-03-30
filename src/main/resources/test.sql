CREATE TABLE IF NOT EXISTS table_mover.source
(
    id   BIGSERIAL PRIMARY KEY,
    name VARCHAR,
    age  integer,
    is_active boolean
);

CREATE TABLE IF NOT EXISTS table_mover.target
(
    id   BIGSERIAL PRIMARY KEY,
    name VARCHAR,
    age  integer,
    is_active boolean
);

drop table table_mover.source;
drop table table_mover.target;


INSERT INTO table_mover.source (name, age, is_active )
SELECT 'name_' || generate_series(1, 1000),
       FLOOR(RANDOM() * 80 + 18)::INT,
    (RANDOM() * 2)::INT::BOOLEAN
FROM generate_series(1, 100);

select count(*) from table_mover.source;
select count(*) from table_mover.target;
select * from table_mover.target;
select count(*)
           truncate table table_mover.source;
truncate table table_mover.target;

SELECT * FROM information_schema.columns WHERE table_name = 'source'