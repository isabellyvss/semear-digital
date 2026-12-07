-- Dados FICTÍCIOS para desenvolvimento e demonstração. Nenhum dado real de família.
INSERT INTO item (nome, unidade, saldo_atual, quantidade_minima, qtd_por_cesta, item_cesta_padrao) VALUES
  ('Arroz', 'kg', 200.00, 50.00, 5.00, TRUE),
  ('Feijão', 'kg', 80.00, 20.00, 2.00, TRUE),
  ('Óleo', 'un', 11.00, 10.00, 1.00, TRUE),
  ('Açúcar', 'kg', 40.00, 10.00, 1.00, TRUE),
  ('Macarrão', 'pct', 60.00, 15.00, 2.00, TRUE),
  ('Leite em pó', 'un', 3.00, 10.00, 0.00, FALSE);

INSERT INTO familia (nome_responsavel, telefone, endereco, qtd_moradores, prioridade, ativa, data_cadastro, consentimento_lgpd) VALUES
  ('Maria Aparecida Souza', '11987654521', 'Rua das Flores, 100 - Jd. Cristiane', 4, 'ALTA', TRUE, CURRENT_DATE, TRUE),
  ('Mariana Lopes', '11976540387', 'Rua Ipê, 25 - Vila Pires', 3, 'MEDIA', TRUE, CURRENT_DATE, TRUE),
  ('Marcos Ribeiro', '11965437712', 'Av. Central, 900 - Jd. Cristiane', 5, 'ALTA', TRUE, CURRENT_DATE, TRUE);
