--
-- PostgreSQL database dump
--

-- Dumped from database version 17.4 (Debian 17.4-1.pgdg120+2)
-- Dumped by pg_dump version 17.4

-- Started on 2025-04-17 19:32:54 UTC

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
-- TOC entry 217 (class 1259 OID 16385)
-- Name: COURSES; Type: TABLE; Schema: public; Owner: forus
--

CREATE TABLE public."COURSES" (
    id character(10) NOT NULL,
    name character varying(128) NOT NULL,
    school character varying(128) NOT NULL
);


ALTER TABLE public."COURSES" OWNER TO forus;

--
-- TOC entry 3438 (class 0 OID 0)
-- Dependencies: 217
-- Name: TABLE "COURSES"; Type: COMMENT; Schema: public; Owner: forus
--

COMMENT ON TABLE public."COURSES" IS 'This table contains all the information about the academic courses.';


--
-- TOC entry 3439 (class 0 OID 0)
-- Dependencies: 217
-- Name: COLUMN "COURSES".school; Type: COMMENT; Schema: public; Owner: forus
--

COMMENT ON COLUMN public."COURSES".school IS 'We could create another table, but maybe it''s better to stick to a "dummy project" configuration.';


--
-- TOC entry 218 (class 1259 OID 16388)
-- Name: COURSES_SUBJECTS; Type: TABLE; Schema: public; Owner: forus
--

CREATE TABLE public."COURSES_SUBJECTS" (
    course character(10) NOT NULL,
    subject character(10) NOT NULL,
    semester boolean NOT NULL,
    year smallint NOT NULL,
    "isExpired" boolean NOT NULL,
    id character(10) NOT NULL
);


ALTER TABLE public."COURSES_SUBJECTS" OWNER TO forus;

--
-- TOC entry 3440 (class 0 OID 0)
-- Dependencies: 218
-- Name: TABLE "COURSES_SUBJECTS"; Type: COMMENT; Schema: public; Owner: forus
--

COMMENT ON TABLE public."COURSES_SUBJECTS" IS 'This table memorizes the combinations between courses and subjects.';


--
-- TOC entry 3441 (class 0 OID 0)
-- Dependencies: 218
-- Name: COLUMN "COURSES_SUBJECTS"."isExpired"; Type: COMMENT; Schema: public; Owner: forus
--

COMMENT ON COLUMN public."COURSES_SUBJECTS"."isExpired" IS 'Flag which indicates the validity of an entry, but it is useful for record purposes.';


--
-- TOC entry 219 (class 1259 OID 16391)
-- Name: NOTES; Type: TABLE; Schema: public; Owner: forus
--

CREATE TABLE public."NOTES" (
    id character(10) NOT NULL,
    file bytea NOT NULL,
    description character varying(2048),
    owner character varying(256) NOT NULL,
    "courseSubjectId" character(10),
    "createdAt" timestamp(0) without time zone NOT NULL,
    "lastEditedAt" timestamp(0) without time zone NOT NULL
);


ALTER TABLE public."NOTES" OWNER TO forus;

--
-- TOC entry 3442 (class 0 OID 0)
-- Dependencies: 219
-- Name: TABLE "NOTES"; Type: COMMENT; Schema: public; Owner: forus
--

COMMENT ON TABLE public."NOTES" IS 'This table memorizes the information about notes.';


--
-- TOC entry 3443 (class 0 OID 0)
-- Dependencies: 219
-- Name: COLUMN "NOTES".file; Type: COMMENT; Schema: public; Owner: forus
--

COMMENT ON COLUMN public."NOTES".file IS 'Maybe we could memorize the files on the disk, but we would have to mask the direct access to the resources.';


--
-- TOC entry 220 (class 1259 OID 16396)
-- Name: PROFESSORS; Type: TABLE; Schema: public; Owner: forus
--

CREATE TABLE public."PROFESSORS" (
    id character(10) NOT NULL,
    name character varying(128) NOT NULL,
    surname character varying(128) NOT NULL
);


ALTER TABLE public."PROFESSORS" OWNER TO forus;

--
-- TOC entry 3444 (class 0 OID 0)
-- Dependencies: 220
-- Name: TABLE "PROFESSORS"; Type: COMMENT; Schema: public; Owner: forus
--

COMMENT ON TABLE public."PROFESSORS" IS 'This table will memorize professors.';


--
-- TOC entry 221 (class 1259 OID 16399)
-- Name: RESPONSES; Type: TABLE; Schema: public; Owner: forus
--

CREATE TABLE public."RESPONSES" (
    id character(10) NOT NULL,
    content character varying(2048) NOT NULL,
    topic character(10) NOT NULL,
    "user" character varying(256) NOT NULL,
    "createdAt" timestamp(0) without time zone NOT NULL,
    "lastEditedAt" timestamp(0) without time zone NOT NULL
);


ALTER TABLE public."RESPONSES" OWNER TO forus;

--
-- TOC entry 3445 (class 0 OID 0)
-- Dependencies: 221
-- Name: TABLE "RESPONSES"; Type: COMMENT; Schema: public; Owner: forus
--

COMMENT ON TABLE public."RESPONSES" IS 'This table constains all the messages about the open topics.';


--
-- TOC entry 222 (class 1259 OID 16404)
-- Name: REVIEWS; Type: TABLE; Schema: public; Owner: forus
--

CREATE TABLE public."REVIEWS" (
    id character(10) NOT NULL,
    score smallint NOT NULL,
    description character varying(2048),
    "user" character varying(256) NOT NULL,
    subject character(10),
    professor character(10),
    "createdAt" timestamp(0) without time zone NOT NULL,
    "lastEditedAt" timestamp(0) without time zone NOT NULL
);


ALTER TABLE public."REVIEWS" OWNER TO forus;

--
-- TOC entry 3446 (class 0 OID 0)
-- Dependencies: 222
-- Name: TABLE "REVIEWS"; Type: COMMENT; Schema: public; Owner: forus
--

COMMENT ON TABLE public."REVIEWS" IS 'This table memorizes the reviews data of the users.';


--
-- TOC entry 223 (class 1259 OID 16409)
-- Name: SAVED_NOTES; Type: TABLE; Schema: public; Owner: forus
--

CREATE TABLE public."SAVED_NOTES" (
    "user" character varying(256) NOT NULL,
    note character(10) NOT NULL
);


ALTER TABLE public."SAVED_NOTES" OWNER TO forus;

--
-- TOC entry 3447 (class 0 OID 0)
-- Dependencies: 223
-- Name: TABLE "SAVED_NOTES"; Type: COMMENT; Schema: public; Owner: forus
--

COMMENT ON TABLE public."SAVED_NOTES" IS 'This table memorizes all the notes that are saved by users.';


--
-- TOC entry 224 (class 1259 OID 16412)
-- Name: SUBJECTS; Type: TABLE; Schema: public; Owner: forus
--

CREATE TABLE public."SUBJECTS" (
    id character(10) NOT NULL,
    name character varying(128) NOT NULL
);


ALTER TABLE public."SUBJECTS" OWNER TO forus;

--
-- TOC entry 3448 (class 0 OID 0)
-- Dependencies: 224
-- Name: TABLE "SUBJECTS"; Type: COMMENT; Schema: public; Owner: forus
--

COMMENT ON TABLE public."SUBJECTS" IS 'This table contains the possible subjects in the university.';


--
-- TOC entry 225 (class 1259 OID 16418)
-- Name: TOPICS; Type: TABLE; Schema: public; Owner: forus
--

CREATE TABLE public."TOPICS" (
    id character(10) NOT NULL,
    title character varying(256) NOT NULL,
    description character varying(2048),
    owner character varying(256) NOT NULL,
    "createdAt" timestamp(0) without time zone NOT NULL,
    "lastEditedAt" timestamp(0) with time zone NOT NULL
);


ALTER TABLE public."TOPICS" OWNER TO forus;

--
-- TOC entry 3449 (class 0 OID 0)
-- Dependencies: 225
-- Name: TABLE "TOPICS"; Type: COMMENT; Schema: public; Owner: forus
--

COMMENT ON TABLE public."TOPICS" IS 'This table contains all the topics information.';


--
-- TOC entry 226 (class 1259 OID 16423)
-- Name: USERS; Type: TABLE; Schema: public; Owner: forus
--

CREATE TABLE public."USERS" (
    email character varying(256) NOT NULL,
    username character varying(32) NOT NULL,
    psswrd character varying(64) NOT NULL,
    name character varying(128) NOT NULL,
    surname character varying(128) NOT NULL,
    "isAdmin" boolean NOT NULL,
    description character varying(2048),
    course character(10),
    salt character varying(32) NOT NULL
);


ALTER TABLE public."USERS" OWNER TO forus;

--
-- TOC entry 3450 (class 0 OID 0)
-- Dependencies: 226
-- Name: TABLE "USERS"; Type: COMMENT; Schema: public; Owner: forus
--

COMMENT ON TABLE public."USERS" IS 'The table that will store all the users main information.';


--
-- TOC entry 3451 (class 0 OID 0)
-- Dependencies: 226
-- Name: COLUMN "USERS".email; Type: COMMENT; Schema: public; Owner: forus
--

COMMENT ON COLUMN public."USERS".email IS 'Not very efficient in searching, but we can save space on the disk.';


--
-- TOC entry 3452 (class 0 OID 0)
-- Dependencies: 226
-- Name: COLUMN "USERS".username; Type: COMMENT; Schema: public; Owner: forus
--

COMMENT ON COLUMN public."USERS".username IS 'The max size of the attribute is for safety reasons.';


--
-- TOC entry 3423 (class 0 OID 16385)
-- Dependencies: 217
-- Data for Name: COURSES; Type: TABLE DATA; Schema: public; Owner: forus
--

COPY public."COURSES" (id, name, school) FROM stdin;
Vb8f3N9yPq	Computer engineering	Department of information engineering
\.


--
-- TOC entry 3424 (class 0 OID 16388)
-- Dependencies: 218
-- Data for Name: COURSES_SUBJECTS; Type: TABLE DATA; Schema: public; Owner: forus
--

COPY public."COURSES_SUBJECTS" (course, subject, semester, year, "isExpired", id) FROM stdin;
Vb8f3N9yPq	t4R7Zk9eW1	t	1	f	Lk5dF8mY2x
\.


--
-- TOC entry 3425 (class 0 OID 16391)
-- Dependencies: 219
-- Data for Name: NOTES; Type: TABLE DATA; Schema: public; Owner: forus
--

COPY public."NOTES" (id, file, description, owner, "courseSubjectId", "createdAt", "lastEditedAt") FROM stdin;
\.


--
-- TOC entry 3426 (class 0 OID 16396)
-- Dependencies: 220
-- Data for Name: PROFESSORS; Type: TABLE DATA; Schema: public; Owner: forus
--

COPY public."PROFESSORS" (id, name, surname) FROM stdin;
7xK9pQ2aLm	Pinco	Pallo
\.


--
-- TOC entry 3427 (class 0 OID 16399)
-- Dependencies: 221
-- Data for Name: RESPONSES; Type: TABLE DATA; Schema: public; Owner: forus
--

COPY public."RESPONSES" (id, content, topic, "user", "createdAt", "lastEditedAt") FROM stdin;
\.


--
-- TOC entry 3428 (class 0 OID 16404)
-- Dependencies: 222
-- Data for Name: REVIEWS; Type: TABLE DATA; Schema: public; Owner: forus
--

COPY public."REVIEWS" (id, score, description, "user", subject, professor, "createdAt", "lastEditedAt") FROM stdin;
\.


--
-- TOC entry 3429 (class 0 OID 16409)
-- Dependencies: 223
-- Data for Name: SAVED_NOTES; Type: TABLE DATA; Schema: public; Owner: forus
--

COPY public."SAVED_NOTES" ("user", note) FROM stdin;
\.


--
-- TOC entry 3430 (class 0 OID 16412)
-- Dependencies: 224
-- Data for Name: SUBJECTS; Type: TABLE DATA; Schema: public; Owner: forus
--

COPY public."SUBJECTS" (id, name) FROM stdin;
t4R7Zk9eW1	Web applications
\.


--
-- TOC entry 3431 (class 0 OID 16418)
-- Dependencies: 225
-- Data for Name: TOPICS; Type: TABLE DATA; Schema: public; Owner: forus
--

COPY public."TOPICS" (id, title, description, owner, "createdAt", "lastEditedAt") FROM stdin;
\.


--
-- TOC entry 3248 (class 2606 OID 16429)
-- Name: COURSES_SUBJECTS COURSES_SUBJECTS_pkey; Type: CONSTRAINT; Schema: public; Owner: forus
--

ALTER TABLE ONLY public."COURSES_SUBJECTS"
    ADD CONSTRAINT "COURSES_SUBJECTS_pkey" PRIMARY KEY (id);


--
-- TOC entry 3246 (class 2606 OID 16431)
-- Name: COURSES COURSES_pkey; Type: CONSTRAINT; Schema: public; Owner: forus
--

ALTER TABLE ONLY public."COURSES"
    ADD CONSTRAINT "COURSES_pkey" PRIMARY KEY (id);


--
-- TOC entry 3250 (class 2606 OID 16433)
-- Name: NOTES NOTES_pkey; Type: CONSTRAINT; Schema: public; Owner: forus
--

ALTER TABLE ONLY public."NOTES"
    ADD CONSTRAINT "NOTES_pkey" PRIMARY KEY (id);


--
-- TOC entry 3252 (class 2606 OID 16435)
-- Name: PROFESSORS PROFESSORS_pkey; Type: CONSTRAINT; Schema: public; Owner: forus
--

ALTER TABLE ONLY public."PROFESSORS"
    ADD CONSTRAINT "PROFESSORS_pkey" PRIMARY KEY (id);


--
-- TOC entry 3254 (class 2606 OID 16437)
-- Name: RESPONSES RESPONSES_pkey; Type: CONSTRAINT; Schema: public; Owner: forus
--

ALTER TABLE ONLY public."RESPONSES"
    ADD CONSTRAINT "RESPONSES_pkey" PRIMARY KEY (id);


--
-- TOC entry 3256 (class 2606 OID 16439)
-- Name: REVIEWS REVIEWS_pkey; Type: CONSTRAINT; Schema: public; Owner: forus
--

ALTER TABLE ONLY public."REVIEWS"
    ADD CONSTRAINT "REVIEWS_pkey" PRIMARY KEY (id);


--
-- TOC entry 3258 (class 2606 OID 16441)
-- Name: SAVED_NOTES SAVED_NOTES_pkey; Type: CONSTRAINT; Schema: public; Owner: forus
--

ALTER TABLE ONLY public."SAVED_NOTES"
    ADD CONSTRAINT "SAVED_NOTES_pkey" PRIMARY KEY ("user", note);


--
-- TOC entry 3260 (class 2606 OID 16443)
-- Name: SUBJECTS SUBJECTS_pkey; Type: CONSTRAINT; Schema: public; Owner: forus
--

ALTER TABLE ONLY public."SUBJECTS"
    ADD CONSTRAINT "SUBJECTS_pkey" PRIMARY KEY (id);


--
-- TOC entry 3262 (class 2606 OID 16447)
-- Name: TOPICS TOPICS_pkey; Type: CONSTRAINT; Schema: public; Owner: forus
--

ALTER TABLE ONLY public."TOPICS"
    ADD CONSTRAINT "TOPICS_pkey" PRIMARY KEY (id);


--
-- TOC entry 3264 (class 2606 OID 16449)
-- Name: USERS USERS_pkey; Type: CONSTRAINT; Schema: public; Owner: forus
--

ALTER TABLE ONLY public."USERS"
    ADD CONSTRAINT "USERS_pkey" PRIMARY KEY (email);


--
-- TOC entry 3277 (class 2606 OID 16450)
-- Name: USERS course; Type: FK CONSTRAINT; Schema: public; Owner: forus
--

ALTER TABLE ONLY public."USERS"
    ADD CONSTRAINT course FOREIGN KEY (course) REFERENCES public."COURSES"(id) ON UPDATE CASCADE ON DELETE SET NULL NOT VALID;


--
-- TOC entry 3265 (class 2606 OID 16455)
-- Name: COURSES_SUBJECTS course; Type: FK CONSTRAINT; Schema: public; Owner: forus
--

ALTER TABLE ONLY public."COURSES_SUBJECTS"
    ADD CONSTRAINT course FOREIGN KEY (course) REFERENCES public."COURSES"(id) ON UPDATE CASCADE ON DELETE CASCADE NOT VALID;


--
-- TOC entry 3267 (class 2606 OID 16460)
-- Name: NOTES courseSubjectId; Type: FK CONSTRAINT; Schema: public; Owner: forus
--

ALTER TABLE ONLY public."NOTES"
    ADD CONSTRAINT "courseSubjectId" FOREIGN KEY ("courseSubjectId") REFERENCES public."COURSES_SUBJECTS"(id) ON UPDATE CASCADE ON DELETE SET NULL NOT VALID;


--
-- TOC entry 3274 (class 2606 OID 16465)
-- Name: SAVED_NOTES note; Type: FK CONSTRAINT; Schema: public; Owner: forus
--

ALTER TABLE ONLY public."SAVED_NOTES"
    ADD CONSTRAINT note FOREIGN KEY (note) REFERENCES public."NOTES"(id) ON UPDATE CASCADE ON DELETE CASCADE NOT VALID;


--
-- TOC entry 3276 (class 2606 OID 16470)
-- Name: TOPICS owner; Type: FK CONSTRAINT; Schema: public; Owner: forus
--

ALTER TABLE ONLY public."TOPICS"
    ADD CONSTRAINT owner FOREIGN KEY (owner) REFERENCES public."USERS"(email) ON UPDATE CASCADE ON DELETE CASCADE NOT VALID;


--
-- TOC entry 3268 (class 2606 OID 16475)
-- Name: NOTES owner; Type: FK CONSTRAINT; Schema: public; Owner: forus
--

ALTER TABLE ONLY public."NOTES"
    ADD CONSTRAINT owner FOREIGN KEY (owner) REFERENCES public."USERS"(email) ON UPDATE CASCADE ON DELETE CASCADE NOT VALID;


--
-- TOC entry 3271 (class 2606 OID 16485)
-- Name: REVIEWS professor; Type: FK CONSTRAINT; Schema: public; Owner: forus
--

ALTER TABLE ONLY public."REVIEWS"
    ADD CONSTRAINT professor FOREIGN KEY (professor) REFERENCES public."PROFESSORS"(id) ON UPDATE CASCADE ON DELETE CASCADE NOT VALID;


--
-- TOC entry 3272 (class 2606 OID 16495)
-- Name: REVIEWS subject; Type: FK CONSTRAINT; Schema: public; Owner: forus
--

ALTER TABLE ONLY public."REVIEWS"
    ADD CONSTRAINT subject FOREIGN KEY (subject) REFERENCES public."COURSES_SUBJECTS"(id) ON UPDATE CASCADE ON DELETE CASCADE NOT VALID;


--
-- TOC entry 3266 (class 2606 OID 16500)
-- Name: COURSES_SUBJECTS subject; Type: FK CONSTRAINT; Schema: public; Owner: forus
--

ALTER TABLE ONLY public."COURSES_SUBJECTS"
    ADD CONSTRAINT subject FOREIGN KEY (subject) REFERENCES public."SUBJECTS"(id) ON UPDATE CASCADE ON DELETE CASCADE NOT VALID;


--
-- TOC entry 3269 (class 2606 OID 16505)
-- Name: RESPONSES topic; Type: FK CONSTRAINT; Schema: public; Owner: forus
--

ALTER TABLE ONLY public."RESPONSES"
    ADD CONSTRAINT topic FOREIGN KEY (topic) REFERENCES public."TOPICS"(id) ON UPDATE CASCADE ON DELETE CASCADE NOT VALID;


--
-- TOC entry 3275 (class 2606 OID 16510)
-- Name: SAVED_NOTES user; Type: FK CONSTRAINT; Schema: public; Owner: forus
--

ALTER TABLE ONLY public."SAVED_NOTES"
    ADD CONSTRAINT "user" FOREIGN KEY ("user") REFERENCES public."USERS"(email) ON UPDATE CASCADE ON DELETE CASCADE NOT VALID;


--
-- TOC entry 3273 (class 2606 OID 16515)
-- Name: REVIEWS user; Type: FK CONSTRAINT; Schema: public; Owner: forus
--

ALTER TABLE ONLY public."REVIEWS"
    ADD CONSTRAINT "user" FOREIGN KEY ("user") REFERENCES public."USERS"(email) ON UPDATE CASCADE ON DELETE CASCADE NOT VALID;


--
-- TOC entry 3270 (class 2606 OID 16520)
-- Name: RESPONSES user; Type: FK CONSTRAINT; Schema: public; Owner: forus
--

ALTER TABLE ONLY public."RESPONSES"
    ADD CONSTRAINT "user" FOREIGN KEY ("user") REFERENCES public."USERS"(email) ON UPDATE CASCADE ON DELETE CASCADE NOT VALID;


-- Completed on 2025-04-17 19:32:54 UTC

--
-- PostgreSQL database dump complete
--

