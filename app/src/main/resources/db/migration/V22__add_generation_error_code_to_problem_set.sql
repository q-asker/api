-- V22: 생성 실패 사유 저장
--
-- problem_set.generation_error_code  생성이 FAILED 로 끝난 사유(ExceptionMessage 이름). 진행 상황을 폴링으로 조회하므로
--                                    어느 인스턴스가 응답하든 같은 사유를 사용자에게 전할 수 있게 세트에 남긴다.
--                                    실패하지 않은 세트와 이 컬럼 도입 전 실패 세트는 NULL.

ALTER TABLE problem_set
    ADD COLUMN generation_error_code VARCHAR(50) NULL;

INSERT INTO pii_classification (table_name, column_name, strategy, note)
VALUES ('problem_set', 'generation_error_code', 'SAFE', '생성 실패 사유 코드')
ON DUPLICATE KEY UPDATE strategy = VALUES(strategy), note = VALUES(note);
