--
-- PostgreSQL database dump
--

\restrict 8DPe6h1udgpFPB0IRl78CvMSyZRETb0NgjsUuK6sh6KJqOhsV6TpHJe6AbQMtT2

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
-- Name: robots; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.robots (
    id bigint NOT NULL,
    nombre character varying(80) NOT NULL,
    tarea character varying(100) NOT NULL,
    estado character varying(20) NOT NULL,
    CONSTRAINT robots_estado_check CHECK (((estado)::text = ANY ((ARRAY['DISPONIBLE'::character varying, 'MANTENIMIENTO'::character varying])::text[])))
);


--
-- Data for Name: robots; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.robots (id, nombre, tarea, estado) FROM stdin;
1	Brazo R-01	Soldadura de carrocería	DISPONIBLE
3	Brazo R-03	Inspección de uniones	MANTENIMIENTO
2	Brazo R-02	Montaje de paneles	DISPONIBLE
\.


--
-- Name: robots robots_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.robots
    ADD CONSTRAINT robots_pkey PRIMARY KEY (id);


--
-- PostgreSQL database dump complete
--

\unrestrict 8DPe6h1udgpFPB0IRl78CvMSyZRETb0NgjsUuK6sh6KJqOhsV6TpHJe6AbQMtT2

