alter table quote add column review_decision varchar(10);
alter table quote add column review_comment varchar(500);
alter table quote add column reviewed_by varchar(50);
alter table quote add column reviewed_at timestamp(6) with time zone;
