-- Создание таблицы "wiki_word"
CREATE TABLE IF NOT EXISTS wiki_word (
    id BIGSERIAL PRIMARY KEY,
    word_text VARCHAR(255) NOT NULL,
    part_of_speech VARCHAR(50),
    definition TEXT NOT NULL,  -- Увеличено до TEXT для хранения длинных определений
    synonyms TEXT,  -- Изменено на множественное число и тип TEXT для удобства
    antonyms TEXT,  -- Изменено на множественное число и тип TEXT для удобства
    pronunciation VARCHAR(255),
    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW()
    );

-- Создание таблицы "wiki_word_phrase"
CREATE TABLE IF NOT EXISTS wiki_word_phrase (
    id BIGSERIAL PRIMARY KEY,
    word_id BIGINT REFERENCES wiki_word(id) ON DELETE CASCADE,
    phrase TEXT NOT NULL,  -- Увеличено до TEXT для хранения длинных фраз
    example TEXT,
    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW()
    );
