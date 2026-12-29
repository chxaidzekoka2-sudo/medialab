-- ისტორიაში სიახლის წაშლაც იწერება: material_public_id-სა და material_title-ში სიახლის კოდი და სათაურია.
ALTER TABLE audit_log
    DROP CONSTRAINT audit_log_action_check,
    ADD CONSTRAINT audit_log_action_check
        CHECK (action IN ('REQUESTED', 'APPROVED', 'REJECTED', 'ADDED', 'REVOKED', 'RESTORED',
                          'MATERIAL_ADDED', 'MATERIAL_EDITED', 'MATERIAL_SUBMITTED', 'MATERIAL_APPROVED',
                          'MATERIAL_RETURNED', 'MATERIAL_REJECTED', 'MATERIAL_PUBLISHED', 'MATERIAL_DEACTIVATED',
                          'MATERIAL_DELETED', 'EDIT_SAVED', 'EDIT_SUBMITTED', 'EDIT_APPROVED', 'EDIT_RETURNED',
                          'EDIT_REJECTED', 'DEACTIVATE_REQUESTED', 'DEACTIVATE_RETURNED', 'DELETE_REQUESTED',
                          'DELETE_RETURNED', 'NEWS_DELETED'));
