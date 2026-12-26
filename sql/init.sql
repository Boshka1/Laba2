CREATE TABLE IF NOT EXISTS clients (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    activity_type VARCHAR(150) NOT NULL,
    address VARCHAR(300) NOT NULL,
    phone VARCHAR(30) NOT NULL,
    inn VARCHAR(12) NOT NULL UNIQUE,
    email VARCHAR(150) NOT NULL
);

INSERT INTO clients (name, activity_type, address, phone, inn, email) VALUES
    ('ООО "СтройИнвест"', 'Строительство', 'г. Краснодар, ул. Красная, д. 120', '+7 (999) 123-45-67', '2310123456', 'info@stroyinvest.ru'),
    ('АО "КубаньАгро"', 'Сельское хозяйство', 'г. Краснодар, ул. Северная, д. 45', '+7 (861) 222-33-44', '2311987654', 'agro@kuban.ru'),
    ('ООО "АйтиСофт"', 'Разработка ПО', 'г. Сочи, ул. Навагинская, д. 7', '88005553535', '2320555666', 'hello@itsoft.digital'),
    ('ИП Иванов Иван Иванович', 'Консалтинг', 'г. Краснодар, ул. Ставропольская, д. 88', '+7 (918) 444-55-66', '231234567890', 'ivanov@consult.ru'),
    ('ООО "ЮгЛогистика"', 'Логистика', 'г. Новороссийск, ул. Советов, д. 19', '+7 (961) 777-88-99', '2315112233', 'office@yuglog.ru')
ON CONFLICT (inn) DO NOTHING;
