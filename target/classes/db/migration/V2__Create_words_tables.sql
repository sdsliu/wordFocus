CREATE TABLE word (
                      id BIGSERIAL PRIMARY KEY,
                      sky_eng_id VARCHAR(255) NOT NULL,
                      word_id INT,
                      difficulty_level VARCHAR(50),
                      part_of_speech_code VARCHAR(50),
                      prefix VARCHAR(10),
                      text VARCHAR(255),
                      sound_url VARCHAR(500),
                      transcription VARCHAR(255),
                      updated_at TIMESTAMP,
                      mnemonics VARCHAR(500),
                      translation_text VARCHAR(255),
                      translation_note VARCHAR(255),
                      definition_text VARCHAR(500),
                      definition_sound_url VARCHAR(500)
);

CREATE TABLE examples (
                          id BIGSERIAL PRIMARY KEY,
                          word_id BIGINT NOT NULL,
                          example_text VARCHAR(500),
                          example_sound_url VARCHAR(500),
                          CONSTRAINT fk_word_id FOREIGN KEY (word_id) REFERENCES word (id) ON DELETE CASCADE
);

CREATE TABLE meanings (
                          id BIGSERIAL PRIMARY KEY,
                          word_id BIGINT NOT NULL,
                          meaning_id BIGINT,
                          frequency_percent DECIMAL,
                          part_of_speech_abbreviation VARCHAR(50),
                          translation_text VARCHAR(255),
                          translation_note VARCHAR(255),
                          CONSTRAINT fk_word_id_meaning FOREIGN KEY (word_id) REFERENCES word (id) ON DELETE CASCADE
);