create table `alert`(
`id` bigint not null auto_increment,
`user_id` bigint,
`sent` tinyint(1) not null default 0,
`creaed_at` timestamp not null default current_timestamp,
primary key (`id`)

)engine=InnoDB default charset=utf8mb4 collate=utf8mb4_unicode_ci;