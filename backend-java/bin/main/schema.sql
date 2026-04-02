create table if not exists users (
    id bigserial primary key,
    full_name varchar(100) not null,
    email varchar(255) not null unique,
    password varchar(255) not null,
    email_verified boolean not null default false,
    created_at timestamp not null default current_timestamp,
    updated_at timestamp,
    last_login timestamp
);

create table if not exists employees (
    id bigserial primary key,
    name varchar(255) not null,
    email varchar(255) not null,
    phone varchar(100) not null,
    address text not null,
    office_location varchar(100) not null,
    resume_file varchar(512)
);

create table if not exists job_applications (
    id bigserial primary key,
    user_id bigint not null,
    job_title varchar(255) not null,
    company varchar(255) not null,
    applicant_name varchar(255) not null,
    applicant_email varchar(255) not null,
    applicant_phone varchar(100) not null,
    cover_letter text not null,
    resume_url varchar(512) not null,
    status varchar(50) not null default 'SUBMITTED',
    interview_date timestamp,
    meeting_link varchar(512),
    notes text,
    created_at timestamp not null default current_timestamp,
    updated_at timestamp
);


