-- ============================================================================
-- V2 : Seed geography, clinics and demo doctors.
-- Demo doctor secret is "1234" (BCrypt). Change/remove for production.
-- Fixed UUIDs are used so references are stable and re-runnable.
-- ============================================================================

-- ---- Districts --------------------------------------------------------------
INSERT INTO district (id, name, created_at, updated_at) VALUES
 ('d1000000-0000-0000-0000-000000000001', 'Chuy',  now(), now()),
 ('d1000000-0000-0000-0000-000000000002', 'Osh',   now(), now());

-- ---- Regions ----------------------------------------------------------------
INSERT INTO region (id, name, district_id, created_at, updated_at) VALUES
 ('e1000000-0000-0000-0000-000000000001', 'Bishkek',  'd1000000-0000-0000-0000-000000000001', now(), now()),
 ('e1000000-0000-0000-0000-000000000002', 'Sokuluk',  'd1000000-0000-0000-0000-000000000001', now(), now()),
 ('e1000000-0000-0000-0000-000000000003', 'Osh City', 'd1000000-0000-0000-0000-000000000002', now(), now());

-- ---- Villages ---------------------------------------------------------------
INSERT INTO village (id, name, region_id, created_at, updated_at) VALUES
 ('f1000000-0000-0000-0000-000000000001', 'Bishkek Center', 'e1000000-0000-0000-0000-000000000001', now(), now()),
 ('f1000000-0000-0000-0000-000000000002', 'Sokuluk',        'e1000000-0000-0000-0000-000000000002', now(), now()),
 ('f1000000-0000-0000-0000-000000000003', 'Osh Center',     'e1000000-0000-0000-0000-000000000003', now(), now());

-- ---- Streets ----------------------------------------------------------------
INSERT INTO street (id, name, village_id, created_at, updated_at) VALUES
 ('51000000-0000-0000-0000-000000000001', 'Chuy Avenue',  'f1000000-0000-0000-0000-000000000001', now(), now()),
 ('51000000-0000-0000-0000-000000000002', 'Manas Avenue', 'f1000000-0000-0000-0000-000000000001', now(), now()),
 ('51000000-0000-0000-0000-000000000003', 'Lenin Street', 'f1000000-0000-0000-0000-000000000003', now(), now());

-- ---- Clinics ----------------------------------------------------------------
INSERT INTO clinic (id, name, code, created_at, updated_at) VALUES
 ('c1000000-0000-0000-0000-000000000001', 'Republican Neurology Center', 'CL001', now(), now()),
 ('c1000000-0000-0000-0000-000000000002', 'Osh Regional Hospital', 'CL002', now(), now());

-- ---- Demo doctors (secret = "1234") ----------------------------------------
INSERT INTO doctor (id, full_name, doctor_code, password_hash, clinic_id, enabled, created_at, updated_at) VALUES
 ('a1000000-0000-0000-0000-000000000001', 'Aigerim Bekova', '100001',
   '$2a$10$eMubdJTv/jrWkFbk7CL.oOrP42KWnNqEn1fZBICFGpcm5B05BvgWW',
   'c1000000-0000-0000-0000-000000000001', TRUE, now(), now()),
 ('a1000000-0000-0000-0000-000000000002', 'Nurlan Osmonov', '100002',
   '$2a$10$eMubdJTv/jrWkFbk7CL.oOrP42KWnNqEn1fZBICFGpcm5B05BvgWW',
   'c1000000-0000-0000-0000-000000000002', TRUE, now(), now());
