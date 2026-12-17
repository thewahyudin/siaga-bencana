INSERT INTO disaster_types (id, name, description) VALUES
    (1, 'Kebakaran', 'Kebakaran pemukiman, gedung, atau lahan'),
    (2, 'Banjir', 'Genangan atau banjir bandang di area terdampak'),
    (3, 'Gempa Bumi', 'Kerusakan struktur dan evakuasi pasca gempa'),
    (4, 'Tanah Longsor', 'Longsoran tanah yang menutup akses atau menimpa bangunan')
ON CONFLICT (id) DO NOTHING;

SELECT setval('disaster_types_id_seq', (SELECT COALESCE(MAX(id), 1) FROM disaster_types));
