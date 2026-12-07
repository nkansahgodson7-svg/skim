-- Calls the ingest function every 2 hours. URL and shared secret are read from Vault at run time,
-- so nothing sensitive is committed. Create them once (SQL editor):
--   select vault.create_secret('https://<ref>.supabase.co/functions/v1/ingest', 'ingest_url');
--   select vault.create_secret('<same value as supabase secrets INGEST_SECRET>', 'ingest_secret');

create extension if not exists pg_cron;
create extension if not exists pg_net;

select cron.schedule('ingest', '0 */2 * * *', $$
  select net.http_post(
    url := (select decrypted_secret from vault.decrypted_secrets where name = 'ingest_url'),
    headers := jsonb_build_object(
      'content-type', 'application/json',
      'x-cron-secret', (select decrypted_secret from vault.decrypted_secrets where name = 'ingest_secret')),
    body := '{}'::jsonb,
    timeout_milliseconds := 120000);
$$);
