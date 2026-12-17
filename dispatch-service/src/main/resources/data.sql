INSERT INTO teams (id, team_name, city, address, latitude, longitude, phone_number, availability) VALUES
    (1, 'Tim Damkar Jakarta Pusat', 'Jakarta Pusat', 'Jl. KH Zainul Arifin No. 71', -6.1650, 106.8120, '0811100001', 'AVAILABLE'),
    (2, 'Tim SAR Jakarta Selatan', 'Jakarta Selatan', 'Jl. TB Simatupang No. 15', -6.2920, 106.8250, '0811100002', 'AVAILABLE'),
    (3, 'Tim Tanggap Darurat Bandung', 'Bandung', 'Jl. Sukabumi No. 17', -6.9175, 107.6191, '0811100003', 'AVAILABLE')
ON CONFLICT (id) DO NOTHING;

SELECT setval('teams_id_seq', (SELECT COALESCE(MAX(id), 1) FROM teams));

INSERT INTO team_competencies (team_id, disaster_type_id) VALUES
    (1, 1), (1, 2),
    (2, 2), (2, 3), (2, 4),
    (3, 1), (3, 3), (3, 4)
ON CONFLICT (team_id, disaster_type_id) DO NOTHING;
