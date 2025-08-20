
CREATE TABLE camb_words (
    id                 SERIAL PRIMARY KEY,          -- Уникальный идентификатор слова
    word               VARCHAR(30) NOT NULL,        -- Само слово
    part_of_speech     VARCHAR(20),                 -- «Доминирующая» часть речи слова
    present_participle VARCHAR(50),                 -- Форма present participle
    past_tense         VARCHAR(50),                 -- Форма past tense
    past_participle    VARCHAR(50)                  -- Форма past participle
);

COMMENT ON TABLE  camb_words                    IS 'Список слов-лемм из Cambridge Dictionary';
COMMENT ON COLUMN camb_words.id                 IS 'Уникальный идентификатор слова (SERIAL)';
COMMENT ON COLUMN camb_words.word               IS 'Лемма (headword)';
COMMENT ON COLUMN camb_words.part_of_speech     IS 'Основная часть речи (noun/verb/…)';
COMMENT ON COLUMN camb_words.present_participle IS 'Present participle (если есть)';
COMMENT ON COLUMN camb_words.past_tense         IS 'Past tense формы глагола';
COMMENT ON COLUMN camb_words.past_participle    IS 'Past participle формы глагола';


CREATE TABLE camb_definitions (
    id               SERIAL PRIMARY KEY,             -- Уникальный идентификатор определения
    sense_id         VARCHAR(32) NOT NULL UNIQUE,           -- Идентификатор sense из Cambridge (data-wl-senseid)
    word_id          INT NOT NULL,                   -- FK на camb_words
    short_definition VARCHAR(50),                    -- Guideword (короткое определение)
    definition       TEXT,                           -- Полный текст определения
    level            VARCHAR(10),                    -- CEFR-уровень (A1 … C2)
    part_of_speech   VARCHAR(50),                    -- Часть речи в данном sense
    translation      VARCHAR(50),                       -- Перевод на русский (если парсили)

    CONSTRAINT uq_word_sense     UNIQUE (word_id, sense_id),   -- и дополнительно уникален внутри слова

    FOREIGN KEY (word_id) REFERENCES camb_words(id)
);

COMMENT ON TABLE  camb_definitions                  IS 'Определения (senses) слова';
COMMENT ON COLUMN camb_definitions.id               IS 'Auto-id определения';
COMMENT ON COLUMN camb_definitions.sense_id         IS 'Стабильный ключ Cambridge (senseid)';
COMMENT ON COLUMN camb_definitions.word_id          IS 'FK на camb_words';
COMMENT ON COLUMN camb_definitions.short_definition IS 'Короткое поределение';
COMMENT ON COLUMN camb_definitions.definition       IS 'Основной текст определения';
COMMENT ON COLUMN camb_definitions.level            IS 'Уровень владения (A1…C2)';
COMMENT ON COLUMN camb_definitions.part_of_speech   IS 'Часть речи данного sense';
COMMENT ON COLUMN camb_definitions.translation      IS 'Русский перевод';


CREATE TABLE camb_examples (
    id             SERIAL PRIMARY KEY,                  -- Уникальный идентификатор примера
    word_id        INT NOT NULL,                        --FK → camb_words
    definition_id  INT NOT NULL,                      -- FK на camb_definitions.id
    sense_id       VARCHAR(32) NOT NULL,              -- Дублируем для загрузок из CSV
    example        TEXT,                              -- Текст примера
    FOREIGN KEY (word_id)       REFERENCES camb_words(id),
    FOREIGN KEY (definition_id) REFERENCES camb_definitions(id),
    FOREIGN KEY (sense_id)     REFERENCES camb_definitions(sense_id)
);

COMMENT ON TABLE  camb_examples               IS 'Примеры предложений для sense';
COMMENT ON COLUMN camb_examples.id            IS 'Auto-id примера';
COMMENT ON COLUMN camb_examples.definition_id IS 'FK на camb_definitions';
COMMENT ON COLUMN camb_examples.sense_id      IS 'Ключ Cambridge, позволяет грузить CSV без внутреннего id';
COMMENT ON COLUMN camb_examples.example       IS 'Пример употребления слова';


CREATE TABLE camb_phrasal_verbs (
    id            SERIAL PRIMARY KEY,            -- Уникальный идентификатор записи
    word_id       INT NOT NULL,                  -- FK на camb_words
    word_text     VARCHAR(30) NOT NULL,              -- Лемма (дублируем для CSV)
    phrasal_verb  VARCHAR(100),                  -- Текст фразового глагола
    FOREIGN KEY (word_id) REFERENCES camb_words(id)
);

COMMENT ON TABLE  camb_phrasal_verbs                IS 'Фразовые глаголы со словом-леммой';
COMMENT ON COLUMN camb_phrasal_verbs.id             IS 'Auto-id фразового глагола';
COMMENT ON COLUMN camb_phrasal_verbs.word_id        IS 'FK на camb_words';
COMMENT ON COLUMN camb_phrasal_verbs.phrasal_verb   IS 'Фразовый глагол (run out, look after …)';


CREATE TABLE camb_idioms (
    id       SERIAL PRIMARY KEY,                -- Уникальный идентификатор идиомы
    word_id  INT NOT NULL,                      -- FK на camb_words
    idiom    TEXT,                              -- Текст идиомы
    FOREIGN KEY (word_id) REFERENCES camb_words(id)
);

COMMENT ON TABLE  camb_idioms           IS 'Идиомы и устойчивые фразы со словом';
COMMENT ON COLUMN camb_idioms.id        IS 'Auto-id идиомы';
COMMENT ON COLUMN camb_idioms.word_id   IS 'FK на camb_words';
COMMENT ON COLUMN camb_idioms.idiom     IS 'Текст идиомы (make love, at all costs …)';
