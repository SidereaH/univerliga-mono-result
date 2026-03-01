create table categories (
    id varchar(100) primary key,
    name varchar(255) not null,
    active boolean not null,
    created_at timestamp with time zone not null,
    updated_at timestamp with time zone not null
);

create table subcategories (
    id varchar(100) primary key,
    category_id varchar(100) not null references categories(id),
    name varchar(255) not null,
    polarity varchar(16) not null check (polarity in ('POSITIVE', 'NEGATIVE')),
    active boolean not null,
    created_at timestamp with time zone not null,
    updated_at timestamp with time zone not null
);

create table reviews (
    id varchar(100) primary key,
    created_at timestamp with time zone not null,
    updated_at timestamp with time zone not null,
    author_person_id varchar(100) not null,
    target_person_id varchar(100) not null,
    context_type varchar(32) not null check (context_type in ('TASK', 'EPISODE', 'HALF_YEAR_REVIEW')),
    context_ref varchar(255) not null,
    sentiment varchar(16) not null check (sentiment in ('POSITIVE', 'NEGATIVE')),
    rating int,
    comment varchar(2000),
    deleted boolean not null default false,
    constraint chk_reviews_rating check (rating is null or rating between 1 and 5)
);

create table review_tags (
    review_id varchar(100) not null references reviews(id),
    subcategory_id varchar(100) not null references subcategories(id),
    primary key (review_id, subcategory_id)
);

create unique index ux_reviews_unique_active
    on reviews (author_person_id, target_person_id, context_type, context_ref)
    where deleted = false;

create index idx_reviews_target on reviews(target_person_id);
create index idx_reviews_author on reviews(author_person_id);
create index idx_reviews_context on reviews(context_type, context_ref);
