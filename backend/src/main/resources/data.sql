ALTER TABLE usuario DROP COLUMN IF EXISTS senha;

INSERT INTO usuario (id, nome, email, telefone, identity_subject, tipo_usuario)
VALUES 
(1, 'Coordenador Demo', 'coordenador@example.com', '75000000001', '11111111-1111-4111-8111-111111111111', 'COORDENADOR'),
(2, 'Orientador Demo', 'orientador@example.com', '75000000002', '22222222-2222-4222-8222-222222222222', 'ORIENTADOR'),
(3, 'Orientando Demo 1', 'orientando1@example.com', '75000000003', '33333333-3333-4333-8333-333333333333', 'ORIENTANDO'),
(4, 'Orientando Demo 2', 'orientando2@example.com', '75000000004', '44444444-4444-4444-8444-444444444444', 'ORIENTANDO'),
(5, 'Orientando Demo 3', 'orientando3@example.com', '75000000005', '55555555-5555-4555-8555-555555555555', 'ORIENTANDO'),
(6, 'Orientando Demo 4', 'orientando4@example.com', '75000000006', '66666666-6666-4666-8666-666666666666', 'ORIENTANDO'),
(7, 'Orientando Demo 5', 'orientando5@example.com', '75000000007', '77777777-7777-4777-8777-777777777777', 'ORIENTANDO'),
(8, 'Orientando Demo 6', 'orientando6@example.com', '75000000008', '88888888-8888-4888-8888-888888888888', 'ORIENTANDO')
ON CONFLICT (id) DO NOTHING;

UPDATE usuario
SET identity_subject = CASE id
    WHEN 1 THEN '11111111-1111-4111-8111-111111111111'
    WHEN 2 THEN '22222222-2222-4222-8222-222222222222'
    WHEN 3 THEN '33333333-3333-4333-8333-333333333333'
    WHEN 4 THEN '44444444-4444-4444-8444-444444444444'
    WHEN 5 THEN '55555555-5555-4555-8555-555555555555'
    WHEN 6 THEN '66666666-6666-4666-8666-666666666666'
    WHEN 7 THEN '77777777-7777-4777-8777-777777777777'
    WHEN 8 THEN '88888888-8888-4888-8888-888888888888'
END
WHERE id BETWEEN 1 AND 8
  AND identity_subject IS NULL;

ALTER SEQUENCE IF EXISTS usuario_id_seq RESTART WITH 9;


INSERT INTO orientador (area_pesquisa, cargo, orientador_disponivel, projetos_em_orientacao, id, resumo)
VALUES ('Machine Learning', 'Professor', false,6, 2, 'Professor e Doutor pela Universidade Federal da Bahia, com especialização em Inteligência Artificial e Machine Learning.')
ON CONFLICT (id) DO NOTHING;

INSERT INTO orientando (tipo_curso, id)
VALUES
('ADS', 3), 
('REDES', 4),
('REDES', 5),
('ADS', 6),
('REDES', 7),
('ADS', 8)
ON CONFLICT (id) DO NOTHING;

INSERT INTO public.projeto (id, data_cadastro, descricao_projeto, titulo_projeto,
data_ultima_atualizacao, horas_orientacao, progresso, url_imagem, tipo_curso, tipo_projeto, orientando_id,
orientador_id) VALUES
(1, '2024-02-10', 'Desenvolvimento de um Sistema Web para Gestão de Tccs',
'Sistema de Gestão Acadêmica TCC', '2024-02-13', 10, 50, 'assets/img/firmbee-com-gcsNOsPEXfs-unsplash.jpg', 'ADS', 'TCC', 3, 2),
(2, '2024-02-12', 'Aplicação de Inteligência Artificial na Detecção de Doenças',
'Aplicação de IA em Diagnósticos Médicos', '2024-02-15', 15, 70, 'assets/img/markus-winkler-tGBXiHcPKrM-unsplash.jpg', 'REDES', 'ARTIGO', 7, 2),
(3, '2024-02-16', 'Implementação e Análise de Desempenho de uma Rede SDN em Ambiente Corporativo',
'Rede SDN em Ambiente Corporativo', '2024-02-19', 20, 60, 'assets/img/stephen-phillips-hostreviews-co-uk-tN344soypQM-unsplash.jpg', 'REDES', 'ARTIGO', 4, 2),
(4, '2024-02-18', 'Aplicação de Inteligência Artificial na Detecção de Fraudes em Transações Online',
'IA na Detecção de Fraudes', '2024-02-21', 18, 76, 'assets/img/markus-winkler-tGBXiHcPKrM-unsplash.jpg', 'ADS', 'TCC', 5, 2),
(5, '2024-02-14', 'Desenvolvimento de um Sistema Web para Gestão de Atividades Complementares',
'Sistema de Atividades Complementares', '2024-02-17', 5, 25, 'assets/img/taras-shypka-iFSvn82XfGo-unsplash.jpg', 'ADS', 'TCC', 8, 2),
(6, '2024-02-20', 'Segurança em Redes sem Fio: Avaliação e Mitigação de Vulnerabilidades em Ambientes Empresariais',
'Segurança em Redes sem Fio', '2024-02-23', 27, 99, 'assets/img/adem-ay-Tk9m_HP4rgQ-unsplash.jpg', 'REDES', 'ARTIGO', 7, 1)
ON CONFLICT (id) DO NOTHING;

ALTER SEQUENCE IF EXISTS projeto_id_seq RESTART WITH 7;
