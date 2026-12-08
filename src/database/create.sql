create database if not exists museunoticias;

use museunoticias;

create table usuarios (
                          id int not null auto_increment,
                          nome varchar(100) not null,
                          email varchar(100) not null,
                          senha_hash varchar(255) not null,
                          perfil enum('ADMIN', 'LEITOR', 'EDITOR') not null default 'LEITOR',
                          ativo boolean not null default true,
                          criado_em timestamp default current_timestamp,

                          constraint pk_usuarios primary key (id),
                          constraint uq_usuarios_email unique (email)
);


create table categorias (
                            id int not null auto_increment,
                            nome varchar(60) not null,
                            descricao varchar(255) null,

                            constraint pk_categorias primary key (id),
                            constraint uq_categorias_nome unique (nome)
);

create table noticias (
                          id int not null auto_increment,
                          titulo varchar(200) not null,
                          resumo varchar(500) not null,
                          texto text not null,
                          imagem_capa varchar(255) null,
                          status enum('RASCUNHO', 'PUBLICADA', 'ARQUIVADA') not null default 'RASCUNHO',
                          destaque boolean not null default false,
                          data_publicacao datetime null,
                          categoria_id int not null,
                          autor_id int not null,

                          constraint pk_noticias primary key (id),
                          constraint fk_noticias_categorias foreign key (categoria_id) references categorias(id),
                          constraint fk_noticias_usuario foreign key (autor_id) references usuarios(id)
);

