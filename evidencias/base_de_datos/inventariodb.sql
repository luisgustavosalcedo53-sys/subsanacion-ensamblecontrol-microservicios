--
-- PostgreSQL database dump
--

\restrict DWNwqnoLZmcyyaROgvoIR9d0Rg1Azvu2uQdEBt7ghqiukGjassWn93kvmT9hahk

-- Dumped from database version 17.12
-- Dumped by pg_dump version 17.12

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET transaction_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: piezas; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.piezas (
    id bigint NOT NULL,
    nombre character varying(100) NOT NULL,
    stock integer NOT NULL,
    unidad character varying(30) NOT NULL,
    CONSTRAINT piezas_stock_check CHECK ((stock >= 0))
);


--
-- Data for Name: piezas; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.piezas (id, nombre, stock, unidad) FROM stdin;
1	Kit de carrocería	40	kits
3	Conjunto de puertas	30	juegos
2	Panel lateral	120	unidades
\.


--
-- Name: piezas piezas_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.piezas
    ADD CONSTRAINT piezas_pkey PRIMARY KEY (id);


--
-- PostgreSQL database dump complete
--

\unrestrict DWNwqnoLZmcyyaROgvoIR9d0Rg1Azvu2uQdEBt7ghqiukGjassWn93kvmT9hahk

