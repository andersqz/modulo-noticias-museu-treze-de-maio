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




    use museunoticias;

    -- ============================================================
-- 1. USUÁRIOS DE TESTE
-- Nota: substitua os valores de senha_hash pelos hashes gerados
-- pelo algoritmo escolhido no seu projeto Java (ex: BCrypt/SHA-256).
-- ============================================================
    insert into usuarios (nome, email, senha_hash, perfil, ativo) values
                                                                      ('Mariana Souza', 'admin@museutrezedemaio.org.br', '$2a$10$exemploHashAdmin1234567890abcdef', 'ADMIN', true),
                                                                      ('Carlos Eduardo Silva', 'carlos.editor@museutrezedemaio.org.br', '$2a$10$exemploHashEditor1234567890abcde', 'EDITOR', true),
                                                                      ('Fernanda Oliveira', 'fernanda.editor@museutrezedemaio.org.br', '$2a$10$exemploHashEditor234567890abcdef', 'EDITOR', true),
                                                                      ('João Pedro Santos', 'joao.leitor@email.com', '$2a$10$exemploHashLeitor1234567890abcde', 'LEITOR', true);

    -- ============================================================
-- 2. CATEGORIAS
-- ============================================================
    insert into categorias (nome, descricao) values
                                                 ('Exposições', 'Mostras temporárias, permanentes e itinerantes realizadas no museu.'),
                                                 ('Eventos', 'Rodas de conversa, palestras, lançamentos de livros e encontros culturais.'),
                                                 ('Acervo', 'Novas aquisições, restaurações e curiosidades sobre peças históricas.'),
                                                 ('Comunidade', 'Ações sociais, parcerias locais e histórias da comunidade negra santa-mariense.'),
                                                 ('Oficinas', 'Cursos, workshops e atividades educativas abertas ao público e escolas.'),
                                                 ('Datas Comemorativas', 'Programações especiais em datas históricas da cultura afro-brasileira.');

    -- ============================================================
-- 3. NOTÍCIAS
-- Cobre cenários de teste: PUBLICADA (com e sem destaque),
-- RASCUNHO (sem data de publicação) e ARQUIVADA.
-- ============================================================
    insert into noticias (titulo, resumo, texto, imagem_capa, status, destaque, data_publicacao, categoria_id, autor_id) values

-- Publicada + Destaque
(
    'Museu Treze de Maio inaugura exposição "Memórias do Clube"',
    'Nova mostra temporária reúne fotografias, convites antigos e relatos orais sobre os bailes e encontros históricos da instituição.',
    'O Museu Treze de Maio abre nesta sexta-feira a exposição "Memórias do Clube", um mergulho na trajetória da antiga Sociedade Cultural Ferroviária Treze de Maio. A mostra reúne mais de 60 fotografias restauradas, ingressos de bailes das décadas de 1950 a 1980 e depoimentos em áudio de antigos frequentadores. A visitação é gratuita e segue aberta de terça a sábado, das 14h às 18h.',
    'imagens/exposicoes/memorias-do-clube.jpg',
    'PUBLICADA',
    true,
    '2026-11-20 10:00:00',
    1,
    2
),

-- Publicada + Destaque
(
    'Programação especial marca o Mês da Consciência Negra em Santa Maria',
    'Atividades incluem rodas de capoeira, feira de empreendedores negros, saraus e mesas de debate com pesquisadores.',
    'Durante todo o mês de novembro, o Museu Treze de Maio promove uma programação especial em celebração ao Dia da Consciência Negra. Entre os destaques estão a feira de economia criativa no pátio do museu, apresentações de grupos de tambor de sopapo e mesas-redondas com docentes e pesquisadores da história afro-gaúcha. Todas as atividades têm entrada franca.',
    'imagens/datas/consciencia-negra-2026.jpg',
    'PUBLICADA',
    true,
    '2026-11-12 09:30:00',
    6,
    3
),

-- Publicada (normal)
(
    'Acervo recebe doação de jornais históricos da imprensa negra gaúcha',
    'Conjunto de 18 exemplares originais da década de 1960 passa por higienização e catalogação para consulta pública.',
    'A equipe técnica do museu recebeu nesta semana uma importante doação da família Ribeiro: 18 exemplares preservados de periódicos ligados à imprensa negra do Rio Grande do Sul. Os documentos estão passando por processo de higienização e digitalização. Em breve, pesquisadores e estudantes poderão consultar o material tanto presencialmente quanto pelo sistema de acervo.',
    'imagens/acervo/jornais-historicos.jpg',
    'PUBLICADA',
    false,
    '2026-11-05 15:45:00',
    3,
    2
),

-- Publicada (normal)
(
    'Abertas as inscrições para oficina de turbantes e estética afro',
    'Atividade prática acontece no próximo sábado e aborda técnicas de amarração e o significado histórico dos tecidos.',
    'Estão abertas as inscrições para a oficina gratuita "Turbantes: História, Identidade e Amarração", ministrada pela arte-educadora Luciana Mendes. A atividade busca valorizar a ancestralidade e ensinar diferentes estilos de uso no dia a dia. São 25 vagas disponíveis e os materiais básicos serão fornecidos no local.',
    'imagens/oficinas/oficina-turbantes.jpg',
    'PUBLICADA',
    false,
    '2026-10-28 14:00:00',
    5,
    3
),

-- Publicada (normal, sem imagem de capa para testar campo NULL)
(
    'Roda de conversa discute a preservação da memória ferroviária negra',
    'Encontro reúne ex-ferroviários, familiares e estudantes de história para compartilhar vivências sobre a Vila Belga e arredores.',
    'Na próxima quinta-feira, às 19h, o salão principal do Museu Treze de Maio sedia a roda de conversa "Trilhos e Memórias". O evento propõe um diálogo aberto sobre o papel fundamental dos trabalhadores negros na construção e manutenção da malha ferroviária de Santa Maria e na fundação do próprio clube.',
    null,
    'PUBLICADA',
    false,
    '2026-10-18 11:20:00',
    2,
    2
),

-- Publicada (normal)
(
    'Parceria com escolas públicas leva mais de 400 alunos ao museu',
    'Projeto de visitas mediadas aproximou estudantes do ensino fundamental da história afro-brasileira local.',
    'Ao longo do segundo semestre, o projeto "Escola no Museu" recebeu 14 turmas da rede pública de Santa Maria. Durante as visitas mediadas, os estudantes conheceram a história da instituição, participaram de contação de histórias e exploraram o acervo fotográfico. Professores interessados em agendar novas turmas podem entrar em contato com a secretaria.',
    'imagens/comunidade/visita-escolas.jpg',
    'PUBLICADA',
    false,
    '2026-10-02 16:10:00',
    4,
    3
),

-- Rascunho (não deve aparecer no feed)
(
    'Chamada para voluntários na catalogação do acervo fotográfico',
    'Museu prepara edital para estudantes de Arquivologia, História e áreas afins interessados em atuar como voluntários.',
    'Texto em revisão pela coordenação. Definir datas de inscrição, carga horária semanal e critérios de certificação antes da publicação oficial.',
    null,
    'RASCUNHO',
    false,
    null,
    3,
    2
),

-- Arquivada (não deve aparecer no feed)
(
    'Aviso: funcionamento especial durante o feriado de setembro',
    'Confira os horários de abertura do Museu Treze de Maio durante a semana farroupilha.',
    'Informamos à comunidade que, em razão do feriado estadual de 20 de setembro, o Museu Treze de Maio funcionará em horário reduzido, das 14h às 17h. As atividades normais retornam na terça-feira seguinte.',
    null,
    'ARQUIVADA',
    false,
    '2026-09-15 08:00:00',
    4,
    3
);