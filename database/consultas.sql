
SELECT e.id,
       u.nome  AS usuario,
       l.titulo AS livro,
       e.data_emprestimo,
       e.data_prevista,
       e.data_devolucao,
       GREATEST(0, COALESCE(e.data_devolucao, CURRENT_DATE) - e.data_prevista) AS dias_atraso
FROM emprestimo e
         JOIN usuario u ON u.id = e.usuario_id
         JOIN livro   l ON l.id = e.livro_id
ORDER BY e.data_emprestimo DESC, e.id DESC;

SELECT m.id,
       u.nome   AS usuario,
       l.titulo AS livro,
       m.valor,
       m.data_geracao
FROM multa m
         JOIN emprestimo e ON e.id = m.emprestimo_id
         JOIN usuario    u ON u.id = e.usuario_id
         JOIN livro      l ON l.id = e.livro_id
WHERE m.paga = FALSE
ORDER BY m.data_geracao;

SELECT u.nome, u.tipo, COUNT(e.id) AS emprestimos_ativos
FROM usuario u
         LEFT JOIN emprestimo e ON e.usuario_id = u.id AND e.data_devolucao IS NULL
GROUP BY u.id, u.nome, u.tipo
ORDER BY emprestimos_ativos DESC, u.nome;
