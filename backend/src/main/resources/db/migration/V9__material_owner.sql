-- ვინ დაამატა მასალა. ადრე შექმნილებზე უცნობია და ცარიელი რჩება.
ALTER TABLE material ADD COLUMN created_by bigint REFERENCES app_user (id);
CREATE INDEX material_created_by_idx ON material (created_by);
