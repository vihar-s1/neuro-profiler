-- V3: Baron-Cohen AQ-50 (Autism Spectrum Quotient, full 50-item version)
-- Reference: Baron-Cohen et al. (2001), J Autism Dev Disord 31(1):5-17
-- Scoring: each item scores 0 or 1 based on direction; max = 50; clinical threshold = 32
--
-- Direction key:
--   A = "agree" is the autistic-trait response  → Definitely/Slightly agree = score_weight 1
--   D = "disagree" is the autistic-trait response → Definitely/Slightly disagree = score_weight 1
--
-- Per-question direction:
--   A: 2,4,5,6,7,9,12,13,16,18,19,20,21,22,23,26,33,35,39,41,42,43,45,46
--   D: 1,3,8,10,11,14,15,17,24,25,27,28,29,30,31,32,34,36,37,38,40,44,47,48,49,50

-- =====================================================================
-- ASSESSMENT
-- =====================================================================
INSERT INTO assessment (id, v, d, name, description, type, time_limit_seconds, passing_score, max_score, is_active) VALUES
    ('assess-aq50', 0, FALSE,
     'Autism Spectrum Quotient (AQ-50)',
     'The full 50-item Autism Spectrum Quotient developed by Simon Baron-Cohen et al. (2001). Measures autistic traits across five domains: social skill, attention switching, attention to detail, communication, and imagination.',
     'AUTISM_AQ50', 2700, 32, 50, TRUE)
ON CONFLICT (id) DO NOTHING;

-- =====================================================================
-- QUESTIONS (50)
-- =====================================================================
INSERT INTO question (id, v, d, assessment_id, text, order_index, type, points, required) VALUES
    ('q-aq50-01', 0, FALSE, 'assess-aq50', 'I prefer to do things with others rather than on my own.',                                                                          1,  'LIKERT_SCALE', 1, TRUE),
    ('q-aq50-02', 0, FALSE, 'assess-aq50', 'I prefer to do things the same way over and over again.',                                                                           2,  'LIKERT_SCALE', 1, TRUE),
    ('q-aq50-03', 0, FALSE, 'assess-aq50', 'If I try to imagine something, I find it very easy to create a picture in my mind.',                                                3,  'LIKERT_SCALE', 1, TRUE),
    ('q-aq50-04', 0, FALSE, 'assess-aq50', 'I frequently get so strongly absorbed in one thing that I lose sight of other things.',                                             4,  'LIKERT_SCALE', 1, TRUE),
    ('q-aq50-05', 0, FALSE, 'assess-aq50', 'I often notice small sounds when others do not.',                                                                                   5,  'LIKERT_SCALE', 1, TRUE),
    ('q-aq50-06', 0, FALSE, 'assess-aq50', 'I usually notice car number plates or similar strings of information.',                                                             6,  'LIKERT_SCALE', 1, TRUE),
    ('q-aq50-07', 0, FALSE, 'assess-aq50', 'Other people frequently tell me that what I''ve said is impolite, even though I think it is polite.',                               7,  'LIKERT_SCALE', 1, TRUE),
    ('q-aq50-08', 0, FALSE, 'assess-aq50', 'When I''m reading a story, I can easily imagine what the characters might look like.',                                              8,  'LIKERT_SCALE', 1, TRUE),
    ('q-aq50-09', 0, FALSE, 'assess-aq50', 'I am fascinated by dates.',                                                                                                        9,  'LIKERT_SCALE', 1, TRUE),
    ('q-aq50-10', 0, FALSE, 'assess-aq50', 'In a social group, I can easily keep track of several different people''s conversations.',                                         10, 'LIKERT_SCALE', 1, TRUE),
    ('q-aq50-11', 0, FALSE, 'assess-aq50', 'I find social situations easy.',                                                                                                   11, 'LIKERT_SCALE', 1, TRUE),
    ('q-aq50-12', 0, FALSE, 'assess-aq50', 'I tend to notice details that others do not.',                                                                                     12, 'LIKERT_SCALE', 1, TRUE),
    ('q-aq50-13', 0, FALSE, 'assess-aq50', 'I would rather go to a library than a party.',                                                                                     13, 'LIKERT_SCALE', 1, TRUE),
    ('q-aq50-14', 0, FALSE, 'assess-aq50', 'I find making up stories easy.',                                                                                                   14, 'LIKERT_SCALE', 1, TRUE),
    ('q-aq50-15', 0, FALSE, 'assess-aq50', 'I find myself drawn more strongly to people than to things.',                                                                      15, 'LIKERT_SCALE', 1, TRUE),
    ('q-aq50-16', 0, FALSE, 'assess-aq50', 'I tend to have very strong interests, which I get upset about if I can''t pursue.',                                                16, 'LIKERT_SCALE', 1, TRUE),
    ('q-aq50-17', 0, FALSE, 'assess-aq50', 'I enjoy social chit-chat.',                                                                                                        17, 'LIKERT_SCALE', 1, TRUE),
    ('q-aq50-18', 0, FALSE, 'assess-aq50', 'When I talk, it isn''t always easy for others to get a word in edgeways.',                                                         18, 'LIKERT_SCALE', 1, TRUE),
    ('q-aq50-19', 0, FALSE, 'assess-aq50', 'I am fascinated by numbers.',                                                                                                      19, 'LIKERT_SCALE', 1, TRUE),
    ('q-aq50-20', 0, FALSE, 'assess-aq50', 'When I''m reading a story, I find it difficult to work out the characters'' intentions.',                                          20, 'LIKERT_SCALE', 1, TRUE),
    ('q-aq50-21', 0, FALSE, 'assess-aq50', 'I don''t particularly enjoy reading fiction.',                                                                                     21, 'LIKERT_SCALE', 1, TRUE),
    ('q-aq50-22', 0, FALSE, 'assess-aq50', 'I find it hard to make new friends.',                                                                                              22, 'LIKERT_SCALE', 1, TRUE),
    ('q-aq50-23', 0, FALSE, 'assess-aq50', 'I notice patterns in things all the time.',                                                                                        23, 'LIKERT_SCALE', 1, TRUE),
    ('q-aq50-24', 0, FALSE, 'assess-aq50', 'I would rather go to the theatre than a museum.',                                                                                  24, 'LIKERT_SCALE', 1, TRUE),
    ('q-aq50-25', 0, FALSE, 'assess-aq50', 'It does not upset me if my daily routine is disturbed.',                                                                           25, 'LIKERT_SCALE', 1, TRUE),
    ('q-aq50-26', 0, FALSE, 'assess-aq50', 'I frequently find that I don''t know how to keep a conversation going.',                                                           26, 'LIKERT_SCALE', 1, TRUE),
    ('q-aq50-27', 0, FALSE, 'assess-aq50', 'I find it easy to ''read between the lines'' when someone is talking to me.',                                                     27, 'LIKERT_SCALE', 1, TRUE),
    ('q-aq50-28', 0, FALSE, 'assess-aq50', 'I usually concentrate more on the whole picture, rather than the small details.',                                                  28, 'LIKERT_SCALE', 1, TRUE),
    ('q-aq50-29', 0, FALSE, 'assess-aq50', 'I am not very good at remembering phone numbers.',                                                                                 29, 'LIKERT_SCALE', 1, TRUE),
    ('q-aq50-30', 0, FALSE, 'assess-aq50', 'I don''t usually notice small changes in a situation, or a person''s appearance.',                                                 30, 'LIKERT_SCALE', 1, TRUE),
    ('q-aq50-31', 0, FALSE, 'assess-aq50', 'I know how to tell if someone listening to me is getting bored.',                                                                  31, 'LIKERT_SCALE', 1, TRUE),
    ('q-aq50-32', 0, FALSE, 'assess-aq50', 'I find it easy to do more than one thing at once.',                                                                                32, 'LIKERT_SCALE', 1, TRUE),
    ('q-aq50-33', 0, FALSE, 'assess-aq50', 'When I talk on the phone, I''m not sure when it''s my turn to speak.',                                                             33, 'LIKERT_SCALE', 1, TRUE),
    ('q-aq50-34', 0, FALSE, 'assess-aq50', 'I enjoy doing things spontaneously.',                                                                                              34, 'LIKERT_SCALE', 1, TRUE),
    ('q-aq50-35', 0, FALSE, 'assess-aq50', 'I am often the last to understand the point of a joke.',                                                                           35, 'LIKERT_SCALE', 1, TRUE),
    ('q-aq50-36', 0, FALSE, 'assess-aq50', 'I find it easy to work out what someone is thinking or feeling just by looking at their face.',                                    36, 'LIKERT_SCALE', 1, TRUE),
    ('q-aq50-37', 0, FALSE, 'assess-aq50', 'If there is an interruption, I can switch back to what I was doing very quickly.',                                                 37, 'LIKERT_SCALE', 1, TRUE),
    ('q-aq50-38', 0, FALSE, 'assess-aq50', 'I am good at social chit-chat.',                                                                                                   38, 'LIKERT_SCALE', 1, TRUE),
    ('q-aq50-39', 0, FALSE, 'assess-aq50', 'People often tell me that I keep going on and on about the same thing.',                                                            39, 'LIKERT_SCALE', 1, TRUE),
    ('q-aq50-40', 0, FALSE, 'assess-aq50', 'When I was young, I used to enjoy playing games involving pretending with other children.',                                         40, 'LIKERT_SCALE', 1, TRUE),
    ('q-aq50-41', 0, FALSE, 'assess-aq50', 'I like to collect information about categories of things (e.g. types of car, types of bird, types of train, types of plant).',     41, 'LIKERT_SCALE', 1, TRUE),
    ('q-aq50-42', 0, FALSE, 'assess-aq50', 'I find it difficult to imagine what it would be like to be someone else.',                                                         42, 'LIKERT_SCALE', 1, TRUE),
    ('q-aq50-43', 0, FALSE, 'assess-aq50', 'I like to plan any activities I participate in carefully.',                                                                        43, 'LIKERT_SCALE', 1, TRUE),
    ('q-aq50-44', 0, FALSE, 'assess-aq50', 'I enjoy social occasions.',                                                                                                        44, 'LIKERT_SCALE', 1, TRUE),
    ('q-aq50-45', 0, FALSE, 'assess-aq50', 'I find it difficult to work out people''s intentions.',                                                                            45, 'LIKERT_SCALE', 1, TRUE),
    ('q-aq50-46', 0, FALSE, 'assess-aq50', 'New situations make me anxious.',                                                                                                  46, 'LIKERT_SCALE', 1, TRUE),
    ('q-aq50-47', 0, FALSE, 'assess-aq50', 'I enjoy meeting new people.',                                                                                                      47, 'LIKERT_SCALE', 1, TRUE),
    ('q-aq50-48', 0, FALSE, 'assess-aq50', 'I am a good diplomat.',                                                                                                            48, 'LIKERT_SCALE', 1, TRUE),
    ('q-aq50-49', 0, FALSE, 'assess-aq50', 'I am not very good at remembering people''s date of birth.',                                                                      49, 'LIKERT_SCALE', 1, TRUE),
    ('q-aq50-50', 0, FALSE, 'assess-aq50', 'I find it very easy to play games with children that involve pretending things.',                                                  50, 'LIKERT_SCALE', 1, TRUE)
ON CONFLICT (id) DO NOTHING;

-- =====================================================================
-- ANSWER OPTIONS
-- A-direction: Definitely agree=1, Slightly agree=1, Slightly disagree=0, Definitely disagree=0
-- D-direction: Definitely agree=0, Slightly agree=0, Slightly disagree=1, Definitely disagree=1
-- is_correct marks the most autistic-direction response
-- =====================================================================

-- Q1  D: prefer doing things with others (autism = disagree)
INSERT INTO answer_option (id, v, d, question_id, text, order_index, score_weight, is_correct) VALUES
    ('ao-aq50-01-1', 0, FALSE, 'q-aq50-01', 'Definitely agree',   1, 0, FALSE),
    ('ao-aq50-01-2', 0, FALSE, 'q-aq50-01', 'Slightly agree',     2, 0, FALSE),
    ('ao-aq50-01-3', 0, FALSE, 'q-aq50-01', 'Slightly disagree',  3, 1, FALSE),
    ('ao-aq50-01-4', 0, FALSE, 'q-aq50-01', 'Definitely disagree',4, 1, TRUE)
ON CONFLICT (id) DO NOTHING;

-- Q2  A: prefer same routine (autism = agree)
INSERT INTO answer_option (id, v, d, question_id, text, order_index, score_weight, is_correct) VALUES
    ('ao-aq50-02-1', 0, FALSE, 'q-aq50-02', 'Definitely agree',   1, 1, TRUE),
    ('ao-aq50-02-2', 0, FALSE, 'q-aq50-02', 'Slightly agree',     2, 1, FALSE),
    ('ao-aq50-02-3', 0, FALSE, 'q-aq50-02', 'Slightly disagree',  3, 0, FALSE),
    ('ao-aq50-02-4', 0, FALSE, 'q-aq50-02', 'Definitely disagree',4, 0, FALSE)
ON CONFLICT (id) DO NOTHING;

-- Q3  D: easy to imagine pictures (autism = disagree)
INSERT INTO answer_option (id, v, d, question_id, text, order_index, score_weight, is_correct) VALUES
    ('ao-aq50-03-1', 0, FALSE, 'q-aq50-03', 'Definitely agree',   1, 0, FALSE),
    ('ao-aq50-03-2', 0, FALSE, 'q-aq50-03', 'Slightly agree',     2, 0, FALSE),
    ('ao-aq50-03-3', 0, FALSE, 'q-aq50-03', 'Slightly disagree',  3, 1, FALSE),
    ('ao-aq50-03-4', 0, FALSE, 'q-aq50-03', 'Definitely disagree',4, 1, TRUE)
ON CONFLICT (id) DO NOTHING;

-- Q4  A: absorbed in one thing (autism = agree)
INSERT INTO answer_option (id, v, d, question_id, text, order_index, score_weight, is_correct) VALUES
    ('ao-aq50-04-1', 0, FALSE, 'q-aq50-04', 'Definitely agree',   1, 1, TRUE),
    ('ao-aq50-04-2', 0, FALSE, 'q-aq50-04', 'Slightly agree',     2, 1, FALSE),
    ('ao-aq50-04-3', 0, FALSE, 'q-aq50-04', 'Slightly disagree',  3, 0, FALSE),
    ('ao-aq50-04-4', 0, FALSE, 'q-aq50-04', 'Definitely disagree',4, 0, FALSE)
ON CONFLICT (id) DO NOTHING;

-- Q5  A: notice small sounds (autism = agree)
INSERT INTO answer_option (id, v, d, question_id, text, order_index, score_weight, is_correct) VALUES
    ('ao-aq50-05-1', 0, FALSE, 'q-aq50-05', 'Definitely agree',   1, 1, TRUE),
    ('ao-aq50-05-2', 0, FALSE, 'q-aq50-05', 'Slightly agree',     2, 1, FALSE),
    ('ao-aq50-05-3', 0, FALSE, 'q-aq50-05', 'Slightly disagree',  3, 0, FALSE),
    ('ao-aq50-05-4', 0, FALSE, 'q-aq50-05', 'Definitely disagree',4, 0, FALSE)
ON CONFLICT (id) DO NOTHING;

-- Q6  A: notice number plates / strings of info (autism = agree)
INSERT INTO answer_option (id, v, d, question_id, text, order_index, score_weight, is_correct) VALUES
    ('ao-aq50-06-1', 0, FALSE, 'q-aq50-06', 'Definitely agree',   1, 1, TRUE),
    ('ao-aq50-06-2', 0, FALSE, 'q-aq50-06', 'Slightly agree',     2, 1, FALSE),
    ('ao-aq50-06-3', 0, FALSE, 'q-aq50-06', 'Slightly disagree',  3, 0, FALSE),
    ('ao-aq50-06-4', 0, FALSE, 'q-aq50-06', 'Definitely disagree',4, 0, FALSE)
ON CONFLICT (id) DO NOTHING;

-- Q7  A: told my comments are impolite (autism = agree)
INSERT INTO answer_option (id, v, d, question_id, text, order_index, score_weight, is_correct) VALUES
    ('ao-aq50-07-1', 0, FALSE, 'q-aq50-07', 'Definitely agree',   1, 1, TRUE),
    ('ao-aq50-07-2', 0, FALSE, 'q-aq50-07', 'Slightly agree',     2, 1, FALSE),
    ('ao-aq50-07-3', 0, FALSE, 'q-aq50-07', 'Slightly disagree',  3, 0, FALSE),
    ('ao-aq50-07-4', 0, FALSE, 'q-aq50-07', 'Definitely disagree',4, 0, FALSE)
ON CONFLICT (id) DO NOTHING;

-- Q8  D: easily imagine story characters (autism = disagree)
INSERT INTO answer_option (id, v, d, question_id, text, order_index, score_weight, is_correct) VALUES
    ('ao-aq50-08-1', 0, FALSE, 'q-aq50-08', 'Definitely agree',   1, 0, FALSE),
    ('ao-aq50-08-2', 0, FALSE, 'q-aq50-08', 'Slightly agree',     2, 0, FALSE),
    ('ao-aq50-08-3', 0, FALSE, 'q-aq50-08', 'Slightly disagree',  3, 1, FALSE),
    ('ao-aq50-08-4', 0, FALSE, 'q-aq50-08', 'Definitely disagree',4, 1, TRUE)
ON CONFLICT (id) DO NOTHING;

-- Q9  A: fascinated by dates (autism = agree)
INSERT INTO answer_option (id, v, d, question_id, text, order_index, score_weight, is_correct) VALUES
    ('ao-aq50-09-1', 0, FALSE, 'q-aq50-09', 'Definitely agree',   1, 1, TRUE),
    ('ao-aq50-09-2', 0, FALSE, 'q-aq50-09', 'Slightly agree',     2, 1, FALSE),
    ('ao-aq50-09-3', 0, FALSE, 'q-aq50-09', 'Slightly disagree',  3, 0, FALSE),
    ('ao-aq50-09-4', 0, FALSE, 'q-aq50-09', 'Definitely disagree',4, 0, FALSE)
ON CONFLICT (id) DO NOTHING;

-- Q10 D: easily track multiple conversations (autism = disagree)
INSERT INTO answer_option (id, v, d, question_id, text, order_index, score_weight, is_correct) VALUES
    ('ao-aq50-10-1', 0, FALSE, 'q-aq50-10', 'Definitely agree',   1, 0, FALSE),
    ('ao-aq50-10-2', 0, FALSE, 'q-aq50-10', 'Slightly agree',     2, 0, FALSE),
    ('ao-aq50-10-3', 0, FALSE, 'q-aq50-10', 'Slightly disagree',  3, 1, FALSE),
    ('ao-aq50-10-4', 0, FALSE, 'q-aq50-10', 'Definitely disagree',4, 1, TRUE)
ON CONFLICT (id) DO NOTHING;

-- Q11 D: find social situations easy (autism = disagree)
INSERT INTO answer_option (id, v, d, question_id, text, order_index, score_weight, is_correct) VALUES
    ('ao-aq50-11-1', 0, FALSE, 'q-aq50-11', 'Definitely agree',   1, 0, FALSE),
    ('ao-aq50-11-2', 0, FALSE, 'q-aq50-11', 'Slightly agree',     2, 0, FALSE),
    ('ao-aq50-11-3', 0, FALSE, 'q-aq50-11', 'Slightly disagree',  3, 1, FALSE),
    ('ao-aq50-11-4', 0, FALSE, 'q-aq50-11', 'Definitely disagree',4, 1, TRUE)
ON CONFLICT (id) DO NOTHING;

-- Q12 A: notice details others don't (autism = agree)
INSERT INTO answer_option (id, v, d, question_id, text, order_index, score_weight, is_correct) VALUES
    ('ao-aq50-12-1', 0, FALSE, 'q-aq50-12', 'Definitely agree',   1, 1, TRUE),
    ('ao-aq50-12-2', 0, FALSE, 'q-aq50-12', 'Slightly agree',     2, 1, FALSE),
    ('ao-aq50-12-3', 0, FALSE, 'q-aq50-12', 'Slightly disagree',  3, 0, FALSE),
    ('ao-aq50-12-4', 0, FALSE, 'q-aq50-12', 'Definitely disagree',4, 0, FALSE)
ON CONFLICT (id) DO NOTHING;

-- Q13 A: prefer library to party (autism = agree)
INSERT INTO answer_option (id, v, d, question_id, text, order_index, score_weight, is_correct) VALUES
    ('ao-aq50-13-1', 0, FALSE, 'q-aq50-13', 'Definitely agree',   1, 1, TRUE),
    ('ao-aq50-13-2', 0, FALSE, 'q-aq50-13', 'Slightly agree',     2, 1, FALSE),
    ('ao-aq50-13-3', 0, FALSE, 'q-aq50-13', 'Slightly disagree',  3, 0, FALSE),
    ('ao-aq50-13-4', 0, FALSE, 'q-aq50-13', 'Definitely disagree',4, 0, FALSE)
ON CONFLICT (id) DO NOTHING;

-- Q14 D: find making up stories easy (autism = disagree)
INSERT INTO answer_option (id, v, d, question_id, text, order_index, score_weight, is_correct) VALUES
    ('ao-aq50-14-1', 0, FALSE, 'q-aq50-14', 'Definitely agree',   1, 0, FALSE),
    ('ao-aq50-14-2', 0, FALSE, 'q-aq50-14', 'Slightly agree',     2, 0, FALSE),
    ('ao-aq50-14-3', 0, FALSE, 'q-aq50-14', 'Slightly disagree',  3, 1, FALSE),
    ('ao-aq50-14-4', 0, FALSE, 'q-aq50-14', 'Definitely disagree',4, 1, TRUE)
ON CONFLICT (id) DO NOTHING;

-- Q15 D: drawn to people more than things (autism = disagree)
INSERT INTO answer_option (id, v, d, question_id, text, order_index, score_weight, is_correct) VALUES
    ('ao-aq50-15-1', 0, FALSE, 'q-aq50-15', 'Definitely agree',   1, 0, FALSE),
    ('ao-aq50-15-2', 0, FALSE, 'q-aq50-15', 'Slightly agree',     2, 0, FALSE),
    ('ao-aq50-15-3', 0, FALSE, 'q-aq50-15', 'Slightly disagree',  3, 1, FALSE),
    ('ao-aq50-15-4', 0, FALSE, 'q-aq50-15', 'Definitely disagree',4, 1, TRUE)
ON CONFLICT (id) DO NOTHING;

-- Q16 A: very strong interests (autism = agree)
INSERT INTO answer_option (id, v, d, question_id, text, order_index, score_weight, is_correct) VALUES
    ('ao-aq50-16-1', 0, FALSE, 'q-aq50-16', 'Definitely agree',   1, 1, TRUE),
    ('ao-aq50-16-2', 0, FALSE, 'q-aq50-16', 'Slightly agree',     2, 1, FALSE),
    ('ao-aq50-16-3', 0, FALSE, 'q-aq50-16', 'Slightly disagree',  3, 0, FALSE),
    ('ao-aq50-16-4', 0, FALSE, 'q-aq50-16', 'Definitely disagree',4, 0, FALSE)
ON CONFLICT (id) DO NOTHING;

-- Q17 D: enjoy social chit-chat (autism = disagree)
INSERT INTO answer_option (id, v, d, question_id, text, order_index, score_weight, is_correct) VALUES
    ('ao-aq50-17-1', 0, FALSE, 'q-aq50-17', 'Definitely agree',   1, 0, FALSE),
    ('ao-aq50-17-2', 0, FALSE, 'q-aq50-17', 'Slightly agree',     2, 0, FALSE),
    ('ao-aq50-17-3', 0, FALSE, 'q-aq50-17', 'Slightly disagree',  3, 1, FALSE),
    ('ao-aq50-17-4', 0, FALSE, 'q-aq50-17', 'Definitely disagree',4, 1, TRUE)
ON CONFLICT (id) DO NOTHING;

-- Q18 A: others can't get a word in (autism = agree)
INSERT INTO answer_option (id, v, d, question_id, text, order_index, score_weight, is_correct) VALUES
    ('ao-aq50-18-1', 0, FALSE, 'q-aq50-18', 'Definitely agree',   1, 1, TRUE),
    ('ao-aq50-18-2', 0, FALSE, 'q-aq50-18', 'Slightly agree',     2, 1, FALSE),
    ('ao-aq50-18-3', 0, FALSE, 'q-aq50-18', 'Slightly disagree',  3, 0, FALSE),
    ('ao-aq50-18-4', 0, FALSE, 'q-aq50-18', 'Definitely disagree',4, 0, FALSE)
ON CONFLICT (id) DO NOTHING;

-- Q19 A: fascinated by numbers (autism = agree)
INSERT INTO answer_option (id, v, d, question_id, text, order_index, score_weight, is_correct) VALUES
    ('ao-aq50-19-1', 0, FALSE, 'q-aq50-19', 'Definitely agree',   1, 1, TRUE),
    ('ao-aq50-19-2', 0, FALSE, 'q-aq50-19', 'Slightly agree',     2, 1, FALSE),
    ('ao-aq50-19-3', 0, FALSE, 'q-aq50-19', 'Slightly disagree',  3, 0, FALSE),
    ('ao-aq50-19-4', 0, FALSE, 'q-aq50-19', 'Definitely disagree',4, 0, FALSE)
ON CONFLICT (id) DO NOTHING;

-- Q20 A: difficult to work out characters' intentions (autism = agree)
INSERT INTO answer_option (id, v, d, question_id, text, order_index, score_weight, is_correct) VALUES
    ('ao-aq50-20-1', 0, FALSE, 'q-aq50-20', 'Definitely agree',   1, 1, TRUE),
    ('ao-aq50-20-2', 0, FALSE, 'q-aq50-20', 'Slightly agree',     2, 1, FALSE),
    ('ao-aq50-20-3', 0, FALSE, 'q-aq50-20', 'Slightly disagree',  3, 0, FALSE),
    ('ao-aq50-20-4', 0, FALSE, 'q-aq50-20', 'Definitely disagree',4, 0, FALSE)
ON CONFLICT (id) DO NOTHING;

-- Q21 A: don't enjoy reading fiction (autism = agree)
INSERT INTO answer_option (id, v, d, question_id, text, order_index, score_weight, is_correct) VALUES
    ('ao-aq50-21-1', 0, FALSE, 'q-aq50-21', 'Definitely agree',   1, 1, TRUE),
    ('ao-aq50-21-2', 0, FALSE, 'q-aq50-21', 'Slightly agree',     2, 1, FALSE),
    ('ao-aq50-21-3', 0, FALSE, 'q-aq50-21', 'Slightly disagree',  3, 0, FALSE),
    ('ao-aq50-21-4', 0, FALSE, 'q-aq50-21', 'Definitely disagree',4, 0, FALSE)
ON CONFLICT (id) DO NOTHING;

-- Q22 A: hard to make new friends (autism = agree)
INSERT INTO answer_option (id, v, d, question_id, text, order_index, score_weight, is_correct) VALUES
    ('ao-aq50-22-1', 0, FALSE, 'q-aq50-22', 'Definitely agree',   1, 1, TRUE),
    ('ao-aq50-22-2', 0, FALSE, 'q-aq50-22', 'Slightly agree',     2, 1, FALSE),
    ('ao-aq50-22-3', 0, FALSE, 'q-aq50-22', 'Slightly disagree',  3, 0, FALSE),
    ('ao-aq50-22-4', 0, FALSE, 'q-aq50-22', 'Definitely disagree',4, 0, FALSE)
ON CONFLICT (id) DO NOTHING;

-- Q23 A: notice patterns all the time (autism = agree)
INSERT INTO answer_option (id, v, d, question_id, text, order_index, score_weight, is_correct) VALUES
    ('ao-aq50-23-1', 0, FALSE, 'q-aq50-23', 'Definitely agree',   1, 1, TRUE),
    ('ao-aq50-23-2', 0, FALSE, 'q-aq50-23', 'Slightly agree',     2, 1, FALSE),
    ('ao-aq50-23-3', 0, FALSE, 'q-aq50-23', 'Slightly disagree',  3, 0, FALSE),
    ('ao-aq50-23-4', 0, FALSE, 'q-aq50-23', 'Definitely disagree',4, 0, FALSE)
ON CONFLICT (id) DO NOTHING;

-- Q24 D: prefer theatre over museum (autism = disagree — prefer museum/systematic)
INSERT INTO answer_option (id, v, d, question_id, text, order_index, score_weight, is_correct) VALUES
    ('ao-aq50-24-1', 0, FALSE, 'q-aq50-24', 'Definitely agree',   1, 0, FALSE),
    ('ao-aq50-24-2', 0, FALSE, 'q-aq50-24', 'Slightly agree',     2, 0, FALSE),
    ('ao-aq50-24-3', 0, FALSE, 'q-aq50-24', 'Slightly disagree',  3, 1, FALSE),
    ('ao-aq50-24-4', 0, FALSE, 'q-aq50-24', 'Definitely disagree',4, 1, TRUE)
ON CONFLICT (id) DO NOTHING;

-- Q25 D: not upset by disrupted routine (autism = disagree — strong preference for routine)
INSERT INTO answer_option (id, v, d, question_id, text, order_index, score_weight, is_correct) VALUES
    ('ao-aq50-25-1', 0, FALSE, 'q-aq50-25', 'Definitely agree',   1, 0, FALSE),
    ('ao-aq50-25-2', 0, FALSE, 'q-aq50-25', 'Slightly agree',     2, 0, FALSE),
    ('ao-aq50-25-3', 0, FALSE, 'q-aq50-25', 'Slightly disagree',  3, 1, FALSE),
    ('ao-aq50-25-4', 0, FALSE, 'q-aq50-25', 'Definitely disagree',4, 1, TRUE)
ON CONFLICT (id) DO NOTHING;

-- Q26 A: don't know how to keep conversation going (autism = agree)
INSERT INTO answer_option (id, v, d, question_id, text, order_index, score_weight, is_correct) VALUES
    ('ao-aq50-26-1', 0, FALSE, 'q-aq50-26', 'Definitely agree',   1, 1, TRUE),
    ('ao-aq50-26-2', 0, FALSE, 'q-aq50-26', 'Slightly agree',     2, 1, FALSE),
    ('ao-aq50-26-3', 0, FALSE, 'q-aq50-26', 'Slightly disagree',  3, 0, FALSE),
    ('ao-aq50-26-4', 0, FALSE, 'q-aq50-26', 'Definitely disagree',4, 0, FALSE)
ON CONFLICT (id) DO NOTHING;

-- Q27 D: easy to read between the lines (autism = disagree)
INSERT INTO answer_option (id, v, d, question_id, text, order_index, score_weight, is_correct) VALUES
    ('ao-aq50-27-1', 0, FALSE, 'q-aq50-27', 'Definitely agree',   1, 0, FALSE),
    ('ao-aq50-27-2', 0, FALSE, 'q-aq50-27', 'Slightly agree',     2, 0, FALSE),
    ('ao-aq50-27-3', 0, FALSE, 'q-aq50-27', 'Slightly disagree',  3, 1, FALSE),
    ('ao-aq50-27-4', 0, FALSE, 'q-aq50-27', 'Definitely disagree',4, 1, TRUE)
ON CONFLICT (id) DO NOTHING;

-- Q28 D: focus on whole picture not details (autism = disagree — autism focuses on details)
INSERT INTO answer_option (id, v, d, question_id, text, order_index, score_weight, is_correct) VALUES
    ('ao-aq50-28-1', 0, FALSE, 'q-aq50-28', 'Definitely agree',   1, 0, FALSE),
    ('ao-aq50-28-2', 0, FALSE, 'q-aq50-28', 'Slightly agree',     2, 0, FALSE),
    ('ao-aq50-28-3', 0, FALSE, 'q-aq50-28', 'Slightly disagree',  3, 1, FALSE),
    ('ao-aq50-28-4', 0, FALSE, 'q-aq50-28', 'Definitely disagree',4, 1, TRUE)
ON CONFLICT (id) DO NOTHING;

-- Q29 D: not good at remembering phone numbers (autism = disagree — autism = good at number strings)
INSERT INTO answer_option (id, v, d, question_id, text, order_index, score_weight, is_correct) VALUES
    ('ao-aq50-29-1', 0, FALSE, 'q-aq50-29', 'Definitely agree',   1, 0, FALSE),
    ('ao-aq50-29-2', 0, FALSE, 'q-aq50-29', 'Slightly agree',     2, 0, FALSE),
    ('ao-aq50-29-3', 0, FALSE, 'q-aq50-29', 'Slightly disagree',  3, 1, FALSE),
    ('ao-aq50-29-4', 0, FALSE, 'q-aq50-29', 'Definitely disagree',4, 1, TRUE)
ON CONFLICT (id) DO NOTHING;

-- Q30 D: don't notice small changes (autism = disagree — autism = hyper-notice changes)
INSERT INTO answer_option (id, v, d, question_id, text, order_index, score_weight, is_correct) VALUES
    ('ao-aq50-30-1', 0, FALSE, 'q-aq50-30', 'Definitely agree',   1, 0, FALSE),
    ('ao-aq50-30-2', 0, FALSE, 'q-aq50-30', 'Slightly agree',     2, 0, FALSE),
    ('ao-aq50-30-3', 0, FALSE, 'q-aq50-30', 'Slightly disagree',  3, 1, FALSE),
    ('ao-aq50-30-4', 0, FALSE, 'q-aq50-30', 'Definitely disagree',4, 1, TRUE)
ON CONFLICT (id) DO NOTHING;

-- Q31 D: know when listener is bored (autism = disagree)
INSERT INTO answer_option (id, v, d, question_id, text, order_index, score_weight, is_correct) VALUES
    ('ao-aq50-31-1', 0, FALSE, 'q-aq50-31', 'Definitely agree',   1, 0, FALSE),
    ('ao-aq50-31-2', 0, FALSE, 'q-aq50-31', 'Slightly agree',     2, 0, FALSE),
    ('ao-aq50-31-3', 0, FALSE, 'q-aq50-31', 'Slightly disagree',  3, 1, FALSE),
    ('ao-aq50-31-4', 0, FALSE, 'q-aq50-31', 'Definitely disagree',4, 1, TRUE)
ON CONFLICT (id) DO NOTHING;

-- Q32 D: easy to do more than one thing at once (autism = disagree)
INSERT INTO answer_option (id, v, d, question_id, text, order_index, score_weight, is_correct) VALUES
    ('ao-aq50-32-1', 0, FALSE, 'q-aq50-32', 'Definitely agree',   1, 0, FALSE),
    ('ao-aq50-32-2', 0, FALSE, 'q-aq50-32', 'Slightly agree',     2, 0, FALSE),
    ('ao-aq50-32-3', 0, FALSE, 'q-aq50-32', 'Slightly disagree',  3, 1, FALSE),
    ('ao-aq50-32-4', 0, FALSE, 'q-aq50-32', 'Definitely disagree',4, 1, TRUE)
ON CONFLICT (id) DO NOTHING;

-- Q33 A: unsure when it's my turn to speak on phone (autism = agree)
INSERT INTO answer_option (id, v, d, question_id, text, order_index, score_weight, is_correct) VALUES
    ('ao-aq50-33-1', 0, FALSE, 'q-aq50-33', 'Definitely agree',   1, 1, TRUE),
    ('ao-aq50-33-2', 0, FALSE, 'q-aq50-33', 'Slightly agree',     2, 1, FALSE),
    ('ao-aq50-33-3', 0, FALSE, 'q-aq50-33', 'Slightly disagree',  3, 0, FALSE),
    ('ao-aq50-33-4', 0, FALSE, 'q-aq50-33', 'Definitely disagree',4, 0, FALSE)
ON CONFLICT (id) DO NOTHING;

-- Q34 D: enjoy doing things spontaneously (autism = disagree — prefer planning/routine)
INSERT INTO answer_option (id, v, d, question_id, text, order_index, score_weight, is_correct) VALUES
    ('ao-aq50-34-1', 0, FALSE, 'q-aq50-34', 'Definitely agree',   1, 0, FALSE),
    ('ao-aq50-34-2', 0, FALSE, 'q-aq50-34', 'Slightly agree',     2, 0, FALSE),
    ('ao-aq50-34-3', 0, FALSE, 'q-aq50-34', 'Slightly disagree',  3, 1, FALSE),
    ('ao-aq50-34-4', 0, FALSE, 'q-aq50-34', 'Definitely disagree',4, 1, TRUE)
ON CONFLICT (id) DO NOTHING;

-- Q35 A: last to understand the joke (autism = agree)
INSERT INTO answer_option (id, v, d, question_id, text, order_index, score_weight, is_correct) VALUES
    ('ao-aq50-35-1', 0, FALSE, 'q-aq50-35', 'Definitely agree',   1, 1, TRUE),
    ('ao-aq50-35-2', 0, FALSE, 'q-aq50-35', 'Slightly agree',     2, 1, FALSE),
    ('ao-aq50-35-3', 0, FALSE, 'q-aq50-35', 'Slightly disagree',  3, 0, FALSE),
    ('ao-aq50-35-4', 0, FALSE, 'q-aq50-35', 'Definitely disagree',4, 0, FALSE)
ON CONFLICT (id) DO NOTHING;

-- Q36 D: easy to work out feelings from face (autism = disagree)
INSERT INTO answer_option (id, v, d, question_id, text, order_index, score_weight, is_correct) VALUES
    ('ao-aq50-36-1', 0, FALSE, 'q-aq50-36', 'Definitely agree',   1, 0, FALSE),
    ('ao-aq50-36-2', 0, FALSE, 'q-aq50-36', 'Slightly agree',     2, 0, FALSE),
    ('ao-aq50-36-3', 0, FALSE, 'q-aq50-36', 'Slightly disagree',  3, 1, FALSE),
    ('ao-aq50-36-4', 0, FALSE, 'q-aq50-36', 'Definitely disagree',4, 1, TRUE)
ON CONFLICT (id) DO NOTHING;

-- Q37 D: can switch back quickly after interruption (autism = disagree)
INSERT INTO answer_option (id, v, d, question_id, text, order_index, score_weight, is_correct) VALUES
    ('ao-aq50-37-1', 0, FALSE, 'q-aq50-37', 'Definitely agree',   1, 0, FALSE),
    ('ao-aq50-37-2', 0, FALSE, 'q-aq50-37', 'Slightly agree',     2, 0, FALSE),
    ('ao-aq50-37-3', 0, FALSE, 'q-aq50-37', 'Slightly disagree',  3, 1, FALSE),
    ('ao-aq50-37-4', 0, FALSE, 'q-aq50-37', 'Definitely disagree',4, 1, TRUE)
ON CONFLICT (id) DO NOTHING;

-- Q38 D: good at social chit-chat (autism = disagree)
INSERT INTO answer_option (id, v, d, question_id, text, order_index, score_weight, is_correct) VALUES
    ('ao-aq50-38-1', 0, FALSE, 'q-aq50-38', 'Definitely agree',   1, 0, FALSE),
    ('ao-aq50-38-2', 0, FALSE, 'q-aq50-38', 'Slightly agree',     2, 0, FALSE),
    ('ao-aq50-38-3', 0, FALSE, 'q-aq50-38', 'Slightly disagree',  3, 1, FALSE),
    ('ao-aq50-38-4', 0, FALSE, 'q-aq50-38', 'Definitely disagree',4, 1, TRUE)
ON CONFLICT (id) DO NOTHING;

-- Q39 A: told I repeat myself (autism = agree)
INSERT INTO answer_option (id, v, d, question_id, text, order_index, score_weight, is_correct) VALUES
    ('ao-aq50-39-1', 0, FALSE, 'q-aq50-39', 'Definitely agree',   1, 1, TRUE),
    ('ao-aq50-39-2', 0, FALSE, 'q-aq50-39', 'Slightly agree',     2, 1, FALSE),
    ('ao-aq50-39-3', 0, FALSE, 'q-aq50-39', 'Slightly disagree',  3, 0, FALSE),
    ('ao-aq50-39-4', 0, FALSE, 'q-aq50-39', 'Definitely disagree',4, 0, FALSE)
ON CONFLICT (id) DO NOTHING;

-- Q40 D: enjoyed pretend play as a child (autism = disagree)
INSERT INTO answer_option (id, v, d, question_id, text, order_index, score_weight, is_correct) VALUES
    ('ao-aq50-40-1', 0, FALSE, 'q-aq50-40', 'Definitely agree',   1, 0, FALSE),
    ('ao-aq50-40-2', 0, FALSE, 'q-aq50-40', 'Slightly agree',     2, 0, FALSE),
    ('ao-aq50-40-3', 0, FALSE, 'q-aq50-40', 'Slightly disagree',  3, 1, FALSE),
    ('ao-aq50-40-4', 0, FALSE, 'q-aq50-40', 'Definitely disagree',4, 1, TRUE)
ON CONFLICT (id) DO NOTHING;

-- Q41 A: collect info about categories (autism = agree)
INSERT INTO answer_option (id, v, d, question_id, text, order_index, score_weight, is_correct) VALUES
    ('ao-aq50-41-1', 0, FALSE, 'q-aq50-41', 'Definitely agree',   1, 1, TRUE),
    ('ao-aq50-41-2', 0, FALSE, 'q-aq50-41', 'Slightly agree',     2, 1, FALSE),
    ('ao-aq50-41-3', 0, FALSE, 'q-aq50-41', 'Slightly disagree',  3, 0, FALSE),
    ('ao-aq50-41-4', 0, FALSE, 'q-aq50-41', 'Definitely disagree',4, 0, FALSE)
ON CONFLICT (id) DO NOTHING;

-- Q42 A: difficult to imagine being someone else (autism = agree)
INSERT INTO answer_option (id, v, d, question_id, text, order_index, score_weight, is_correct) VALUES
    ('ao-aq50-42-1', 0, FALSE, 'q-aq50-42', 'Definitely agree',   1, 1, TRUE),
    ('ao-aq50-42-2', 0, FALSE, 'q-aq50-42', 'Slightly agree',     2, 1, FALSE),
    ('ao-aq50-42-3', 0, FALSE, 'q-aq50-42', 'Slightly disagree',  3, 0, FALSE),
    ('ao-aq50-42-4', 0, FALSE, 'q-aq50-42', 'Definitely disagree',4, 0, FALSE)
ON CONFLICT (id) DO NOTHING;

-- Q43 A: like to plan activities carefully (autism = agree)
INSERT INTO answer_option (id, v, d, question_id, text, order_index, score_weight, is_correct) VALUES
    ('ao-aq50-43-1', 0, FALSE, 'q-aq50-43', 'Definitely agree',   1, 1, TRUE),
    ('ao-aq50-43-2', 0, FALSE, 'q-aq50-43', 'Slightly agree',     2, 1, FALSE),
    ('ao-aq50-43-3', 0, FALSE, 'q-aq50-43', 'Slightly disagree',  3, 0, FALSE),
    ('ao-aq50-43-4', 0, FALSE, 'q-aq50-43', 'Definitely disagree',4, 0, FALSE)
ON CONFLICT (id) DO NOTHING;

-- Q44 D: enjoy social occasions (autism = disagree)
INSERT INTO answer_option (id, v, d, question_id, text, order_index, score_weight, is_correct) VALUES
    ('ao-aq50-44-1', 0, FALSE, 'q-aq50-44', 'Definitely agree',   1, 0, FALSE),
    ('ao-aq50-44-2', 0, FALSE, 'q-aq50-44', 'Slightly agree',     2, 0, FALSE),
    ('ao-aq50-44-3', 0, FALSE, 'q-aq50-44', 'Slightly disagree',  3, 1, FALSE),
    ('ao-aq50-44-4', 0, FALSE, 'q-aq50-44', 'Definitely disagree',4, 1, TRUE)
ON CONFLICT (id) DO NOTHING;

-- Q45 A: difficult to work out people's intentions (autism = agree)
INSERT INTO answer_option (id, v, d, question_id, text, order_index, score_weight, is_correct) VALUES
    ('ao-aq50-45-1', 0, FALSE, 'q-aq50-45', 'Definitely agree',   1, 1, TRUE),
    ('ao-aq50-45-2', 0, FALSE, 'q-aq50-45', 'Slightly agree',     2, 1, FALSE),
    ('ao-aq50-45-3', 0, FALSE, 'q-aq50-45', 'Slightly disagree',  3, 0, FALSE),
    ('ao-aq50-45-4', 0, FALSE, 'q-aq50-45', 'Definitely disagree',4, 0, FALSE)
ON CONFLICT (id) DO NOTHING;

-- Q46 A: new situations make me anxious (autism = agree)
INSERT INTO answer_option (id, v, d, question_id, text, order_index, score_weight, is_correct) VALUES
    ('ao-aq50-46-1', 0, FALSE, 'q-aq50-46', 'Definitely agree',   1, 1, TRUE),
    ('ao-aq50-46-2', 0, FALSE, 'q-aq50-46', 'Slightly agree',     2, 1, FALSE),
    ('ao-aq50-46-3', 0, FALSE, 'q-aq50-46', 'Slightly disagree',  3, 0, FALSE),
    ('ao-aq50-46-4', 0, FALSE, 'q-aq50-46', 'Definitely disagree',4, 0, FALSE)
ON CONFLICT (id) DO NOTHING;

-- Q47 D: enjoy meeting new people (autism = disagree)
INSERT INTO answer_option (id, v, d, question_id, text, order_index, score_weight, is_correct) VALUES
    ('ao-aq50-47-1', 0, FALSE, 'q-aq50-47', 'Definitely agree',   1, 0, FALSE),
    ('ao-aq50-47-2', 0, FALSE, 'q-aq50-47', 'Slightly agree',     2, 0, FALSE),
    ('ao-aq50-47-3', 0, FALSE, 'q-aq50-47', 'Slightly disagree',  3, 1, FALSE),
    ('ao-aq50-47-4', 0, FALSE, 'q-aq50-47', 'Definitely disagree',4, 1, TRUE)
ON CONFLICT (id) DO NOTHING;

-- Q48 D: am a good diplomat (autism = disagree)
INSERT INTO answer_option (id, v, d, question_id, text, order_index, score_weight, is_correct) VALUES
    ('ao-aq50-48-1', 0, FALSE, 'q-aq50-48', 'Definitely agree',   1, 0, FALSE),
    ('ao-aq50-48-2', 0, FALSE, 'q-aq50-48', 'Slightly agree',     2, 0, FALSE),
    ('ao-aq50-48-3', 0, FALSE, 'q-aq50-48', 'Slightly disagree',  3, 1, FALSE),
    ('ao-aq50-48-4', 0, FALSE, 'q-aq50-48', 'Definitely disagree',4, 1, TRUE)
ON CONFLICT (id) DO NOTHING;

-- Q49 D: not good at remembering birth dates (autism = disagree — autism = strong date memory)
INSERT INTO answer_option (id, v, d, question_id, text, order_index, score_weight, is_correct) VALUES
    ('ao-aq50-49-1', 0, FALSE, 'q-aq50-49', 'Definitely agree',   1, 0, FALSE),
    ('ao-aq50-49-2', 0, FALSE, 'q-aq50-49', 'Slightly agree',     2, 0, FALSE),
    ('ao-aq50-49-3', 0, FALSE, 'q-aq50-49', 'Slightly disagree',  3, 1, FALSE),
    ('ao-aq50-49-4', 0, FALSE, 'q-aq50-49', 'Definitely disagree',4, 1, TRUE)
ON CONFLICT (id) DO NOTHING;

-- Q50 D: very easy to play pretend games with children (autism = disagree)
INSERT INTO answer_option (id, v, d, question_id, text, order_index, score_weight, is_correct) VALUES
    ('ao-aq50-50-1', 0, FALSE, 'q-aq50-50', 'Definitely agree',   1, 0, FALSE),
    ('ao-aq50-50-2', 0, FALSE, 'q-aq50-50', 'Slightly agree',     2, 0, FALSE),
    ('ao-aq50-50-3', 0, FALSE, 'q-aq50-50', 'Slightly disagree',  3, 1, FALSE),
    ('ao-aq50-50-4', 0, FALSE, 'q-aq50-50', 'Definitely disagree',4, 1, TRUE)
ON CONFLICT (id) DO NOTHING;
