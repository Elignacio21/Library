CREATE TABLE author (
    id BIGINT NOT NULL AUTO_INCREMENT,
    biography VARCHAR(255),
    name VARCHAR(255) NOT NULL,
    nationality VARCHAR(255) NOT NULL,
    PRIMARY KEY (id)
);

CREATE TABLE book (
    id BIGINT NOT NULL AUTO_INCREMENT,
    available_copies INT,
    editorial VARCHAR(255) NOT NULL,
    gender VARCHAR(255) NOT NULL,
    title VARCHAR(255) NOT NULL,
    total_copies INT,
    version BIGINT NOT NULL,
    year_of_publication INT,
    author_id BIGINT,
    PRIMARY KEY (id),
    CONSTRAINT fk_book_author FOREIGN KEY (author_id) REFERENCES author (id)
);

CREATE TABLE `user` (
    id BIGINT NOT NULL AUTO_INCREMENT,
    email VARCHAR(255) NOT NULL,
    is_penalized BIT NOT NULL,
    name VARCHAR(255) NOT NULL,
    password VARCHAR(255) NOT NULL,
    penality_date DATETIME(6),
    PRIMARY KEY (id),
    CONSTRAINT uk_user_email UNIQUE (email),
    CONSTRAINT uk_user_name UNIQUE (name)
);

CREATE TABLE loan (
    id BIGINT NOT NULL AUTO_INCREMENT,
    loan_date DATETIME(6),
    return_date DATETIME(6),
    returned BIT NOT NULL,
    stock INT,
    book_id BIGINT,
    user_id BIGINT,
    PRIMARY KEY (id),
    CONSTRAINT fk_loan_book FOREIGN KEY (book_id) REFERENCES book (id),
    CONSTRAINT fk_loan_user FOREIGN KEY (user_id) REFERENCES `user` (id)
);

CREATE TABLE user_roles (
    user_id BIGINT NOT NULL,
    role VARCHAR(255),
    CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES `user` (id)
);