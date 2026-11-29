-- Run once on a database created before reservation cancellation,
-- AFTER the new backend has started at least once.
-- It removes the old unique constraint (showtime_id, seat_id), which would stop
-- a cancelled seat from being booked again. No data is deleted.
-- Running it a second time does nothing.

SET @old_index = (
    SELECT INDEX_NAME
    FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'reservation_seats'
      AND NON_UNIQUE = 0
    GROUP BY INDEX_NAME
    HAVING GROUP_CONCAT(COLUMN_NAME ORDER BY SEQ_IN_INDEX) = 'showtime_id,seat_id'
    LIMIT 1
);

SET @statement = IF(@old_index IS NULL,
    'SELECT ''Nothing to do'' AS result',
    CONCAT('ALTER TABLE reservation_seats DROP INDEX `', @old_index, '`'));

PREPARE drop_old_index FROM @statement;
EXECUTE drop_old_index;
DEALLOCATE PREPARE drop_old_index;
