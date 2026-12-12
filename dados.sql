

INSERT INTO usuario (id, nome, email, tipo) VALUES
                                                (1, 'Ana Souza',         'ana.souza@email.com',    'ALUNO'),
                                                (2, 'Bruno Lima',        'bruno.lima@email.com',   'ALUNO'),
                                                (3, 'Profa. Carla Mendes','carla.mendes@email.com','PROFESSOR'),
                                                (4, 'Diego Alves',       'diego.alves@email.com',  'ALUNO');

INSERT INTO livro (id, titulo, autor, isbn, exemplares_total, exemplares_disponiveis) VALUES
                                                                                          (1, 'Clean Code',                   'Robert C. Martin',         '9780132350884', 3, 2),
                                                                                          (2, 'Effective Java',               'Joshua Bloch',             '9780134685991', 2, 1),
                                                                                          (3, 'Dom Casmurro',                 'Machado de Assis',         '9788535910001', 2, 2),
                                                                                          (4, 'O Pequeno Príncipe',           'Antoine de Saint-Exupéry', '9788522008002', 1, 0),
                                                                                          (5, 'Introdução a Algoritmos',      'Thomas H. Cormen',         '9788535236003', 2, 2),
                                                                                          (6, 'Sistemas de Banco de Dados',   'Ramez Elmasri',            '9788579360004', 1, 0);

-- Os números de disponibilidade acima já descontam os empréstimos ativos abaixo.
INSERT INTO emprestimo (id, usuario_id, livro_id, data_emprestimo, data_prevista, data_devolucao) VALUES
                                                                                                      -- Devolvido com 11 dias de atraso -> gerou multa (Bruno fica bloqueado para novos empréstimos)
                                                                                                      (1, 2, 4, CURRENT_DATE - 30, CURRENT_DATE - 16, CURRENT_DATE - 5),
                                                                                                      -- Ativos no prazo
                                                                                                      (2, 1, 1, CURRENT_DATE - 3,  CURRENT_DATE + 11, NULL),
                                                                                                      (3, 3, 2, CURRENT_DATE - 10, CURRENT_DATE + 20, NULL),
                                                                                                      (5, 3, 4, CURRENT_DATE - 2,  CURRENT_DATE + 28, NULL),
                                                                                                      -- Ativo e ATRASADO há 6 dias (ao devolver, gera multa de R$ 6,00)
                                                                                                      (4, 4, 6, CURRENT_DATE - 20, CURRENT_DATE - 6,  NULL);

INSERT INTO multa (id, emprestimo_id, valor, paga, data_geracao) VALUES
    (1, 1, 11.00, FALSE, CURRENT_DATE - 5);

SELECT setval(pg_get_serial_sequence('usuario',    'id'), (SELECT MAX(id) FROM usuario));
SELECT setval(pg_get_serial_sequence('livro',      'id'), (SELECT MAX(id) FROM livro));
SELECT setval(pg_get_serial_sequence('emprestimo', 'id'), (SELECT MAX(id) FROM emprestimo));
SELECT setval(pg_get_serial_sequence('multa',      'id'), (SELECT MAX(id) FROM multa));
