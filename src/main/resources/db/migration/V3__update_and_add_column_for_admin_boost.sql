ALTER TABLE suggested_service_mapping
RENAME COLUMN is_admin_boosted TO is_sto_admin_boosted;

COMMENT ON COLUMN suggested_service_mapping.is_sto_admin_boosted IS
'Admin boost flag applied to Service Type and Service Option pair (STO).';

ALTER TABLE suggested_service_mapping
ADD COLUMN is_st_admin_boosted BOOLEAN DEFAULT FALSE;

COMMENT ON COLUMN suggested_service_mapping.is_st_admin_boosted IS
'Admin boost flag applied to Service Type (ST).';
