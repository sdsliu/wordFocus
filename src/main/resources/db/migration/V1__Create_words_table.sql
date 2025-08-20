CREATE TABLE words
(
    id                  BIGINT PRIMARY KEY,
    text                VARCHAR(255),
    note                VARCHAR(255),
    translation         VARCHAR(255),
    transcription       VARCHAR(255),
    part_of_speech_code VARCHAR(10),
    word_level          VARCHAR(10),
    image_url           VARCHAR(255),
    sound_url           VARCHAR(255)
);