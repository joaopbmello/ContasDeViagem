create table public.viagens (
  id bigint generated always as identity primary key,
  destino text not null,
  saida text not null,
  inicio text not null,
  fim text not null,
  criada_em timestamptz not null default now()
);

create table public.despesas (
  id bigint generated always as identity primary key,
  viagem_id bigint not null references public.viagens (id) on delete cascade,
  data text not null,
  cidade text not null,
  descricao text not null,
  tipo_comprovante text not null check (tipo_comprovante in ('NOTA_FISCAL', 'RECIBO')),
  valor_em_centavos bigint not null check (valor_em_centavos > 0)
);

create index despesas_viagem_id_idx on public.despesas (viagem_id);

grant usage on schema public to anon;
grant select, insert on public.viagens, public.despesas to anon;

alter table public.viagens enable row level security;
alter table public.despesas enable row level security;

create policy "app lê viagens" on public.viagens for select to anon using (true);
create policy "app cria viagens" on public.viagens for insert to anon with check (true);
create policy "app lê despesas" on public.despesas for select to anon using (true);
create policy "app cria despesas" on public.despesas for insert to anon with check (true);

insert into public.viagens (destino, saida, inicio, fim) values
  ('Sertão do RN', 'Natal/RN', '06/10', '08/10'),
  ('Litoral Norte', 'Natal/RN', '13/10', '14/10');

insert into public.despesas (viagem_id, data, cidade, descricao, tipo_comprovante, valor_em_centavos) values
  (1, '06/10', 'Caicó/RN', 'Café da manhã', 'NOTA_FISCAL', 2550),
  (1, '06/10', 'Jucurutu/RN', 'Almoço', 'RECIBO', 4200),
  (1, '07/10', 'Pau dos Ferros/RN', 'Abastecimento', 'NOTA_FISCAL', 19830),
  (1, '07/10', 'Pau dos Ferros/RN', 'Hotel', 'RECIBO', 14000),
  (2, '13/10', 'Touros/RN', 'Jantar', 'RECIBO', 3500);
