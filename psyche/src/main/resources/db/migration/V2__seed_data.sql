-- V2: Seed assessment definitions
-- IDs are fixed strings so this migration is idempotent if re-run manually.
-- Scoring scales per assessment:
--   ADHD     (ASRS)  : 0-4 per question, 18 questions, max 72
--   Anxiety  (GAD-7) : 0-3 per question,  7 questions, max 21
--   Autism   (AQ-10) : 0-1 per question, 10 questions, max 10
--   Bipolar  (MDQ)   : 0-1 per question, 13 questions, max 13
--   Depression(PHQ-9): 0-3 per question,  9 questions, max 27
--   PTSD     (PCL-5) : 0-4 per question, 20 questions, max 80

-- =====================================================================
-- ASSESSMENTS
-- =====================================================================
INSERT INTO assessment (id, v, d, name, description, type, time_limit_seconds, passing_score, max_score, is_active) VALUES
    ('assess-adhd',       0, FALSE, 'ADHD Assessment',         'Adult ADHD Self-Report Scale (ASRS-v1.1) - A standardized assessment tool for identifying ADHD symptoms in adults',          'ADHD',       1800, 36, 72,  TRUE),
    ('assess-anxiety',    0, FALSE, 'GAD-7 Anxiety Assessment','Generalized Anxiety Disorder 7-item scale - A widely used screening tool for anxiety disorders',                              'ANXIETY',     900, 10, 21,  TRUE),
    ('assess-autism',     0, FALSE, 'Autism Spectrum Quotient','Autism Spectrum Quotient (AQ-10) - A brief screening tool for autism spectrum traits in adults',                              'AUTISM',     1200,  6, 10,  TRUE),
    ('assess-bipolar',    0, FALSE, 'Bipolar Disorder Assessment','Mood Disorder Questionnaire (MDQ) - A screening tool for identifying bipolar disorder symptoms',                           'BIPOLAR',    1200,  7, 13,  TRUE),
    ('assess-depression', 0, FALSE, 'PHQ-9 Depression Assessment','Patient Health Questionnaire-9 - A widely used screening tool for depression severity',                                    'DEPRESSION',  900, 10, 27,  TRUE),
    ('assess-ptsd',       0, FALSE, 'PCL-5 PTSD Assessment',   'PTSD Checklist for DSM-5 - A 20-item self-report measure for assessing PTSD symptoms',                                      'PTSD',       1500, 31, 80,  TRUE)
ON CONFLICT (id) DO NOTHING;

-- =====================================================================
-- QUESTIONS — ADHD (18, LIKERT_SCALE 0-4)
-- =====================================================================
INSERT INTO question (id, v, d, assessment_id, text, order_index, type, points, required) VALUES
    ('q-adhd-01', 0, FALSE, 'assess-adhd', 'How often do you have trouble wrapping up the final details of a project, once the challenging parts have been done?', 1, 'LIKERT_SCALE', 1, TRUE),
    ('q-adhd-02', 0, FALSE, 'assess-adhd', 'How often do you have difficulty getting things in order when you have to do a task that requires organization?', 2, 'LIKERT_SCALE', 1, TRUE),
    ('q-adhd-03', 0, FALSE, 'assess-adhd', 'How often do you have problems remembering appointments or obligations?', 3, 'LIKERT_SCALE', 1, TRUE),
    ('q-adhd-04', 0, FALSE, 'assess-adhd', 'When you have a task that requires a lot of thought, how often do you avoid or delay getting started?', 4, 'LIKERT_SCALE', 1, TRUE),
    ('q-adhd-05', 0, FALSE, 'assess-adhd', 'How often do you fidget or squirm with your hands or feet when you have to sit down for a long time?', 5, 'LIKERT_SCALE', 1, TRUE),
    ('q-adhd-06', 0, FALSE, 'assess-adhd', 'How often do you feel overly active and compelled to do things, like you were driven by a motor?', 6, 'LIKERT_SCALE', 1, TRUE),
    ('q-adhd-07', 0, FALSE, 'assess-adhd', 'How often do you make careless mistakes when you have to work on a boring or difficult project?', 7, 'LIKERT_SCALE', 1, TRUE),
    ('q-adhd-08', 0, FALSE, 'assess-adhd', 'How often do you have difficulty keeping your attention when you are doing boring or repetitive work?', 8, 'LIKERT_SCALE', 1, TRUE),
    ('q-adhd-09', 0, FALSE, 'assess-adhd', 'How often do you have difficulty concentrating on what people say to you, even when they are speaking to you directly?', 9, 'LIKERT_SCALE', 1, TRUE),
    ('q-adhd-10', 0, FALSE, 'assess-adhd', 'How often do you misplace or have difficulty finding things at home or at work?', 10, 'LIKERT_SCALE', 1, TRUE),
    ('q-adhd-11', 0, FALSE, 'assess-adhd', 'How often are you distracted by activity or noise around you?', 11, 'LIKERT_SCALE', 1, TRUE),
    ('q-adhd-12', 0, FALSE, 'assess-adhd', 'How often do you have problems relaxing?', 12, 'LIKERT_SCALE', 1, TRUE),
    ('q-adhd-13', 0, FALSE, 'assess-adhd', 'How often do you find yourself talking too much when you are in social situations?', 13, 'LIKERT_SCALE', 1, TRUE),
    ('q-adhd-14', 0, FALSE, 'assess-adhd', 'When you are in a conversation, how often do you find yourself finishing the sentences of the people you are talking to?', 14, 'LIKERT_SCALE', 1, TRUE),
    ('q-adhd-15', 0, FALSE, 'assess-adhd', 'How often do you have difficulty waiting your turn?', 15, 'LIKERT_SCALE', 1, TRUE),
    ('q-adhd-16', 0, FALSE, 'assess-adhd', 'How often do you interrupt others when they are busy?', 16, 'LIKERT_SCALE', 1, TRUE),
    ('q-adhd-17', 0, FALSE, 'assess-adhd', 'How often do you have trouble doing things in their proper order?', 17, 'LIKERT_SCALE', 1, TRUE),
    ('q-adhd-18', 0, FALSE, 'assess-adhd', 'How often do you feel restless or fidgety?', 18, 'LIKERT_SCALE', 1, TRUE)
ON CONFLICT (id) DO NOTHING;

-- =====================================================================
-- QUESTIONS — ANXIETY GAD-7 (7, LIKERT_SCALE 0-3)
-- =====================================================================
INSERT INTO question (id, v, d, assessment_id, text, order_index, type, points, required) VALUES
    ('q-anx-01', 0, FALSE, 'assess-anxiety', 'Feeling nervous, anxious, or on edge', 1, 'LIKERT_SCALE', 1, TRUE),
    ('q-anx-02', 0, FALSE, 'assess-anxiety', 'Not being able to stop or control worrying', 2, 'LIKERT_SCALE', 1, TRUE),
    ('q-anx-03', 0, FALSE, 'assess-anxiety', 'Worrying too much about different things', 3, 'LIKERT_SCALE', 1, TRUE),
    ('q-anx-04', 0, FALSE, 'assess-anxiety', 'Trouble relaxing', 4, 'LIKERT_SCALE', 1, TRUE),
    ('q-anx-05', 0, FALSE, 'assess-anxiety', 'Being so restless that it is hard to sit still', 5, 'LIKERT_SCALE', 1, TRUE),
    ('q-anx-06', 0, FALSE, 'assess-anxiety', 'Becoming easily annoyed or irritable', 6, 'LIKERT_SCALE', 1, TRUE),
    ('q-anx-07', 0, FALSE, 'assess-anxiety', 'Feeling afraid as if something awful might happen', 7, 'LIKERT_SCALE', 1, TRUE)
ON CONFLICT (id) DO NOTHING;

-- =====================================================================
-- QUESTIONS — AUTISM AQ-10 (10, LIKERT_SCALE 0-1)
-- =====================================================================
INSERT INTO question (id, v, d, assessment_id, text, order_index, type, points, required) VALUES
    ('q-aut-01', 0, FALSE, 'assess-autism', 'I often notice small sounds when others do not.', 1, 'LIKERT_SCALE', 1, TRUE),
    ('q-aut-02', 0, FALSE, 'assess-autism', 'I usually concentrate more on the whole picture, rather than the small details.', 2, 'LIKERT_SCALE', 1, TRUE),
    ('q-aut-03', 0, FALSE, 'assess-autism', 'I find it easy to do more than one thing at once.', 3, 'LIKERT_SCALE', 1, TRUE),
    ('q-aut-04', 0, FALSE, 'assess-autism', 'If there is an interruption, I can switch back to what I was doing very quickly.', 4, 'LIKERT_SCALE', 1, TRUE),
    ('q-aut-05', 0, FALSE, 'assess-autism', 'I find it easy to read between the lines when someone is talking to me.', 5, 'LIKERT_SCALE', 1, TRUE),
    ('q-aut-06', 0, FALSE, 'assess-autism', 'I know how to tell if someone listening to me is getting bored.', 6, 'LIKERT_SCALE', 1, TRUE),
    ('q-aut-07', 0, FALSE, 'assess-autism', 'When I am reading a story, I find it difficult to work out the characters'' intentions.', 7, 'LIKERT_SCALE', 1, TRUE),
    ('q-aut-08', 0, FALSE, 'assess-autism', 'I like to collect information about categories of things (e.g., types of cars, birds, trains, plants).', 8, 'LIKERT_SCALE', 1, TRUE),
    ('q-aut-09', 0, FALSE, 'assess-autism', 'I find it easy to work out what someone is thinking or feeling just by looking at their face.', 9, 'LIKERT_SCALE', 1, TRUE),
    ('q-aut-10', 0, FALSE, 'assess-autism', 'I find it difficult to work out people''s intentions.', 10, 'LIKERT_SCALE', 1, TRUE)
ON CONFLICT (id) DO NOTHING;

-- =====================================================================
-- QUESTIONS — BIPOLAR MDQ (13: 12 YES_NO + 1 LIKERT_SCALE)
-- =====================================================================
INSERT INTO question (id, v, d, assessment_id, text, order_index, type, points, required) VALUES
    ('q-bip-01', 0, FALSE, 'assess-bipolar', 'Has there ever been a period of time when you were not your usual self and you felt so good or so hyper that other people thought you were not your normal self?', 1, 'YES_NO', 1, TRUE),
    ('q-bip-02', 0, FALSE, 'assess-bipolar', 'Has there ever been a period of time when you were not your usual self and you were so irritable that you shouted at people or started fights or arguments?', 2, 'YES_NO', 1, TRUE),
    ('q-bip-03', 0, FALSE, 'assess-bipolar', 'Has there ever been a period of time when you were not your usual self and you were much more active or did many more things than usual?', 3, 'YES_NO', 1, TRUE),
    ('q-bip-04', 0, FALSE, 'assess-bipolar', 'Have there been times when you were not your usual self and you were much more self-confident than usual?', 4, 'YES_NO', 1, TRUE),
    ('q-bip-05', 0, FALSE, 'assess-bipolar', 'Has there ever been a period of time when you were not your usual self and you got much less sleep than usual and you didn''t miss it?', 5, 'YES_NO', 1, TRUE),
    ('q-bip-06', 0, FALSE, 'assess-bipolar', 'Has there ever been a period of time when you were not your usual self and you were much more talkative or spoke much faster than usual?', 6, 'YES_NO', 1, TRUE),
    ('q-bip-07', 0, FALSE, 'assess-bipolar', 'Has there ever been a period of time when you were not your usual self and thoughts raced through your head or you were racing from one idea to the next?', 7, 'YES_NO', 1, TRUE),
    ('q-bip-08', 0, FALSE, 'assess-bipolar', 'Has there ever been a period of time when you were not your usual self and you were so easily distracted by things around you that you had trouble concentrating?', 8, 'YES_NO', 1, TRUE),
    ('q-bip-09', 0, FALSE, 'assess-bipolar', 'When you have had periods like this, how much of a problem did these symptoms cause you?', 9, 'LIKERT_SCALE', 1, TRUE),
    ('q-bip-10', 0, FALSE, 'assess-bipolar', 'Has there ever been a time when other people have told you that you were not your usual self and you seemed to be hyperactive?', 10, 'YES_NO', 1, TRUE),
    ('q-bip-11', 0, FALSE, 'assess-bipolar', 'Have you ever been so irritable that you shouted at people or started fights or arguments?', 11, 'YES_NO', 1, TRUE),
    ('q-bip-12', 0, FALSE, 'assess-bipolar', 'Have you ever felt so good or so hyper that people said you were not your normal self?', 12, 'YES_NO', 1, TRUE),
    ('q-bip-13', 0, FALSE, 'assess-bipolar', 'Has anyone in your family ever had bipolar disorder or manic depression?', 13, 'YES_NO', 1, TRUE)
ON CONFLICT (id) DO NOTHING;

-- =====================================================================
-- QUESTIONS — DEPRESSION PHQ-9 (9, LIKERT_SCALE 0-3)
-- =====================================================================
INSERT INTO question (id, v, d, assessment_id, text, order_index, type, points, required) VALUES
    ('q-dep-01', 0, FALSE, 'assess-depression', 'Little interest or pleasure in doing things', 1, 'LIKERT_SCALE', 1, TRUE),
    ('q-dep-02', 0, FALSE, 'assess-depression', 'Feeling down, depressed, or hopeless', 2, 'LIKERT_SCALE', 1, TRUE),
    ('q-dep-03', 0, FALSE, 'assess-depression', 'Trouble falling or staying asleep, or sleeping too much', 3, 'LIKERT_SCALE', 1, TRUE),
    ('q-dep-04', 0, FALSE, 'assess-depression', 'Feeling tired or having little energy', 4, 'LIKERT_SCALE', 1, TRUE),
    ('q-dep-05', 0, FALSE, 'assess-depression', 'Poor appetite or overeating', 5, 'LIKERT_SCALE', 1, TRUE),
    ('q-dep-06', 0, FALSE, 'assess-depression', 'Feeling bad about yourself - or that you are a failure or have let yourself or your family down', 6, 'LIKERT_SCALE', 1, TRUE),
    ('q-dep-07', 0, FALSE, 'assess-depression', 'Trouble concentrating on things, such as reading the newspaper or watching television', 7, 'LIKERT_SCALE', 1, TRUE),
    ('q-dep-08', 0, FALSE, 'assess-depression', 'Moving or speaking so slowly that other people could have noticed, or the opposite - being so fidgety or restless that you have been moving around a lot more than usual', 8, 'LIKERT_SCALE', 1, TRUE),
    ('q-dep-09', 0, FALSE, 'assess-depression', 'Thoughts that you would be better off dead, or of hurting yourself', 9, 'LIKERT_SCALE', 1, TRUE)
ON CONFLICT (id) DO NOTHING;

-- =====================================================================
-- QUESTIONS — PTSD PCL-5 (20, LIKERT_SCALE 0-4)
-- =====================================================================
INSERT INTO question (id, v, d, assessment_id, text, order_index, type, points, required) VALUES
    ('q-pts-01', 0, FALSE, 'assess-ptsd', 'Repeated, disturbing, and unwanted memories of the stressful experience?', 1, 'LIKERT_SCALE', 1, TRUE),
    ('q-pts-02', 0, FALSE, 'assess-ptsd', 'Repeated, disturbing dreams of the stressful experience?', 2, 'LIKERT_SCALE', 1, TRUE),
    ('q-pts-03', 0, FALSE, 'assess-ptsd', 'Suddenly feeling or acting as if the stressful experience were actually happening again?', 3, 'LIKERT_SCALE', 1, TRUE),
    ('q-pts-04', 0, FALSE, 'assess-ptsd', 'Feeling very upset when something reminded you of the stressful experience?', 4, 'LIKERT_SCALE', 1, TRUE),
    ('q-pts-05', 0, FALSE, 'assess-ptsd', 'Having strong physical reactions when something reminded you of the stressful experience (e.g., heart pounding, trouble breathing, sweating)?', 5, 'LIKERT_SCALE', 1, TRUE),
    ('q-pts-06', 0, FALSE, 'assess-ptsd', 'Avoiding memories, thoughts, or feelings related to the stressful experience?', 6, 'LIKERT_SCALE', 1, TRUE),
    ('q-pts-07', 0, FALSE, 'assess-ptsd', 'Avoiding external reminders of the stressful experience (e.g., people, places, conversations, activities, objects, situations)?', 7, 'LIKERT_SCALE', 1, TRUE),
    ('q-pts-08', 0, FALSE, 'assess-ptsd', 'Trouble remembering important parts of the stressful experience?', 8, 'LIKERT_SCALE', 1, TRUE),
    ('q-pts-09', 0, FALSE, 'assess-ptsd', 'Having strong negative beliefs about yourself, other people, or the world?', 9, 'LIKERT_SCALE', 1, TRUE),
    ('q-pts-10', 0, FALSE, 'assess-ptsd', 'Having strong feelings of blame toward yourself or someone else for the stressful experience or what happened after it?', 10, 'LIKERT_SCALE', 1, TRUE),
    ('q-pts-11', 0, FALSE, 'assess-ptsd', 'Having strong negative feelings such as fear, horror, anger, guilt, or shame?', 11, 'LIKERT_SCALE', 1, TRUE),
    ('q-pts-12', 0, FALSE, 'assess-ptsd', 'Loss of interest in activities that you used to enjoy?', 12, 'LIKERT_SCALE', 1, TRUE),
    ('q-pts-13', 0, FALSE, 'assess-ptsd', 'Feeling distant or cut off from other people?', 13, 'LIKERT_SCALE', 1, TRUE),
    ('q-pts-14', 0, FALSE, 'assess-ptsd', 'Trouble experiencing positive feelings (e.g., being unable to feel happiness or have loving feelings for people close to you)?', 14, 'LIKERT_SCALE', 1, TRUE),
    ('q-pts-15', 0, FALSE, 'assess-ptsd', 'Irritable behavior, angry outbursts, or acting aggressively?', 15, 'LIKERT_SCALE', 1, TRUE),
    ('q-pts-16', 0, FALSE, 'assess-ptsd', 'Taking too many risks or doing things that could cause you harm?', 16, 'LIKERT_SCALE', 1, TRUE),
    ('q-pts-17', 0, FALSE, 'assess-ptsd', 'Being ''superalert'' or watchful or on guard?', 17, 'LIKERT_SCALE', 1, TRUE),
    ('q-pts-18', 0, FALSE, 'assess-ptsd', 'Feeling jumpy or easily startled?', 18, 'LIKERT_SCALE', 1, TRUE),
    ('q-pts-19', 0, FALSE, 'assess-ptsd', 'Having difficulty concentrating?', 19, 'LIKERT_SCALE', 1, TRUE),
    ('q-pts-20', 0, FALSE, 'assess-ptsd', 'Trouble falling or staying asleep?', 20, 'LIKERT_SCALE', 1, TRUE)
ON CONFLICT (id) DO NOTHING;

-- =====================================================================
-- ANSWER OPTIONS
-- Naming: ao-{question_id}-{order}
-- =====================================================================

-- ADHD: 5-point scale (Never=0, Rarely=1, Sometimes=2, Often=3, Very often=4)
INSERT INTO answer_option (id, v, d, question_id, text, order_index, score_weight, is_correct) VALUES
    ('ao-adhd-01-1', 0, FALSE, 'q-adhd-01', 'Never',      1, 0, FALSE), ('ao-adhd-01-2', 0, FALSE, 'q-adhd-01', 'Rarely',     2, 1, FALSE), ('ao-adhd-01-3', 0, FALSE, 'q-adhd-01', 'Sometimes', 3, 2, FALSE), ('ao-adhd-01-4', 0, FALSE, 'q-adhd-01', 'Often',      4, 3, FALSE), ('ao-adhd-01-5', 0, FALSE, 'q-adhd-01', 'Very often', 5, 4, TRUE),
    ('ao-adhd-02-1', 0, FALSE, 'q-adhd-02', 'Never',      1, 0, FALSE), ('ao-adhd-02-2', 0, FALSE, 'q-adhd-02', 'Rarely',     2, 1, FALSE), ('ao-adhd-02-3', 0, FALSE, 'q-adhd-02', 'Sometimes', 3, 2, FALSE), ('ao-adhd-02-4', 0, FALSE, 'q-adhd-02', 'Often',      4, 3, FALSE), ('ao-adhd-02-5', 0, FALSE, 'q-adhd-02', 'Very often', 5, 4, TRUE),
    ('ao-adhd-03-1', 0, FALSE, 'q-adhd-03', 'Never',      1, 0, FALSE), ('ao-adhd-03-2', 0, FALSE, 'q-adhd-03', 'Rarely',     2, 1, FALSE), ('ao-adhd-03-3', 0, FALSE, 'q-adhd-03', 'Sometimes', 3, 2, FALSE), ('ao-adhd-03-4', 0, FALSE, 'q-adhd-03', 'Often',      4, 3, FALSE), ('ao-adhd-03-5', 0, FALSE, 'q-adhd-03', 'Very often', 5, 4, TRUE),
    ('ao-adhd-04-1', 0, FALSE, 'q-adhd-04', 'Never',      1, 0, FALSE), ('ao-adhd-04-2', 0, FALSE, 'q-adhd-04', 'Rarely',     2, 1, FALSE), ('ao-adhd-04-3', 0, FALSE, 'q-adhd-04', 'Sometimes', 3, 2, FALSE), ('ao-adhd-04-4', 0, FALSE, 'q-adhd-04', 'Often',      4, 3, FALSE), ('ao-adhd-04-5', 0, FALSE, 'q-adhd-04', 'Very often', 5, 4, TRUE),
    ('ao-adhd-05-1', 0, FALSE, 'q-adhd-05', 'Never',      1, 0, FALSE), ('ao-adhd-05-2', 0, FALSE, 'q-adhd-05', 'Rarely',     2, 1, FALSE), ('ao-adhd-05-3', 0, FALSE, 'q-adhd-05', 'Sometimes', 3, 2, FALSE), ('ao-adhd-05-4', 0, FALSE, 'q-adhd-05', 'Often',      4, 3, FALSE), ('ao-adhd-05-5', 0, FALSE, 'q-adhd-05', 'Very often', 5, 4, TRUE),
    ('ao-adhd-06-1', 0, FALSE, 'q-adhd-06', 'Never',      1, 0, FALSE), ('ao-adhd-06-2', 0, FALSE, 'q-adhd-06', 'Rarely',     2, 1, FALSE), ('ao-adhd-06-3', 0, FALSE, 'q-adhd-06', 'Sometimes', 3, 2, FALSE), ('ao-adhd-06-4', 0, FALSE, 'q-adhd-06', 'Often',      4, 3, FALSE), ('ao-adhd-06-5', 0, FALSE, 'q-adhd-06', 'Very often', 5, 4, TRUE),
    ('ao-adhd-07-1', 0, FALSE, 'q-adhd-07', 'Never',      1, 0, FALSE), ('ao-adhd-07-2', 0, FALSE, 'q-adhd-07', 'Rarely',     2, 1, FALSE), ('ao-adhd-07-3', 0, FALSE, 'q-adhd-07', 'Sometimes', 3, 2, FALSE), ('ao-adhd-07-4', 0, FALSE, 'q-adhd-07', 'Often',      4, 3, FALSE), ('ao-adhd-07-5', 0, FALSE, 'q-adhd-07', 'Very often', 5, 4, TRUE),
    ('ao-adhd-08-1', 0, FALSE, 'q-adhd-08', 'Never',      1, 0, FALSE), ('ao-adhd-08-2', 0, FALSE, 'q-adhd-08', 'Rarely',     2, 1, FALSE), ('ao-adhd-08-3', 0, FALSE, 'q-adhd-08', 'Sometimes', 3, 2, FALSE), ('ao-adhd-08-4', 0, FALSE, 'q-adhd-08', 'Often',      4, 3, FALSE), ('ao-adhd-08-5', 0, FALSE, 'q-adhd-08', 'Very often', 5, 4, TRUE),
    ('ao-adhd-09-1', 0, FALSE, 'q-adhd-09', 'Never',      1, 0, FALSE), ('ao-adhd-09-2', 0, FALSE, 'q-adhd-09', 'Rarely',     2, 1, FALSE), ('ao-adhd-09-3', 0, FALSE, 'q-adhd-09', 'Sometimes', 3, 2, FALSE), ('ao-adhd-09-4', 0, FALSE, 'q-adhd-09', 'Often',      4, 3, FALSE), ('ao-adhd-09-5', 0, FALSE, 'q-adhd-09', 'Very often', 5, 4, TRUE),
    ('ao-adhd-10-1', 0, FALSE, 'q-adhd-10', 'Never',      1, 0, FALSE), ('ao-adhd-10-2', 0, FALSE, 'q-adhd-10', 'Rarely',     2, 1, FALSE), ('ao-adhd-10-3', 0, FALSE, 'q-adhd-10', 'Sometimes', 3, 2, FALSE), ('ao-adhd-10-4', 0, FALSE, 'q-adhd-10', 'Often',      4, 3, FALSE), ('ao-adhd-10-5', 0, FALSE, 'q-adhd-10', 'Very often', 5, 4, TRUE),
    ('ao-adhd-11-1', 0, FALSE, 'q-adhd-11', 'Never',      1, 0, FALSE), ('ao-adhd-11-2', 0, FALSE, 'q-adhd-11', 'Rarely',     2, 1, FALSE), ('ao-adhd-11-3', 0, FALSE, 'q-adhd-11', 'Sometimes', 3, 2, FALSE), ('ao-adhd-11-4', 0, FALSE, 'q-adhd-11', 'Often',      4, 3, FALSE), ('ao-adhd-11-5', 0, FALSE, 'q-adhd-11', 'Very often', 5, 4, TRUE),
    ('ao-adhd-12-1', 0, FALSE, 'q-adhd-12', 'Never',      1, 0, FALSE), ('ao-adhd-12-2', 0, FALSE, 'q-adhd-12', 'Rarely',     2, 1, FALSE), ('ao-adhd-12-3', 0, FALSE, 'q-adhd-12', 'Sometimes', 3, 2, FALSE), ('ao-adhd-12-4', 0, FALSE, 'q-adhd-12', 'Often',      4, 3, FALSE), ('ao-adhd-12-5', 0, FALSE, 'q-adhd-12', 'Very often', 5, 4, TRUE),
    ('ao-adhd-13-1', 0, FALSE, 'q-adhd-13', 'Never',      1, 0, FALSE), ('ao-adhd-13-2', 0, FALSE, 'q-adhd-13', 'Rarely',     2, 1, FALSE), ('ao-adhd-13-3', 0, FALSE, 'q-adhd-13', 'Sometimes', 3, 2, FALSE), ('ao-adhd-13-4', 0, FALSE, 'q-adhd-13', 'Often',      4, 3, FALSE), ('ao-adhd-13-5', 0, FALSE, 'q-adhd-13', 'Very often', 5, 4, TRUE),
    ('ao-adhd-14-1', 0, FALSE, 'q-adhd-14', 'Never',      1, 0, FALSE), ('ao-adhd-14-2', 0, FALSE, 'q-adhd-14', 'Rarely',     2, 1, FALSE), ('ao-adhd-14-3', 0, FALSE, 'q-adhd-14', 'Sometimes', 3, 2, FALSE), ('ao-adhd-14-4', 0, FALSE, 'q-adhd-14', 'Often',      4, 3, FALSE), ('ao-adhd-14-5', 0, FALSE, 'q-adhd-14', 'Very often', 5, 4, TRUE),
    ('ao-adhd-15-1', 0, FALSE, 'q-adhd-15', 'Never',      1, 0, FALSE), ('ao-adhd-15-2', 0, FALSE, 'q-adhd-15', 'Rarely',     2, 1, FALSE), ('ao-adhd-15-3', 0, FALSE, 'q-adhd-15', 'Sometimes', 3, 2, FALSE), ('ao-adhd-15-4', 0, FALSE, 'q-adhd-15', 'Often',      4, 3, FALSE), ('ao-adhd-15-5', 0, FALSE, 'q-adhd-15', 'Very often', 5, 4, TRUE),
    ('ao-adhd-16-1', 0, FALSE, 'q-adhd-16', 'Never',      1, 0, FALSE), ('ao-adhd-16-2', 0, FALSE, 'q-adhd-16', 'Rarely',     2, 1, FALSE), ('ao-adhd-16-3', 0, FALSE, 'q-adhd-16', 'Sometimes', 3, 2, FALSE), ('ao-adhd-16-4', 0, FALSE, 'q-adhd-16', 'Often',      4, 3, FALSE), ('ao-adhd-16-5', 0, FALSE, 'q-adhd-16', 'Very often', 5, 4, TRUE),
    ('ao-adhd-17-1', 0, FALSE, 'q-adhd-17', 'Never',      1, 0, FALSE), ('ao-adhd-17-2', 0, FALSE, 'q-adhd-17', 'Rarely',     2, 1, FALSE), ('ao-adhd-17-3', 0, FALSE, 'q-adhd-17', 'Sometimes', 3, 2, FALSE), ('ao-adhd-17-4', 0, FALSE, 'q-adhd-17', 'Often',      4, 3, FALSE), ('ao-adhd-17-5', 0, FALSE, 'q-adhd-17', 'Very often', 5, 4, TRUE),
    ('ao-adhd-18-1', 0, FALSE, 'q-adhd-18', 'Never',      1, 0, FALSE), ('ao-adhd-18-2', 0, FALSE, 'q-adhd-18', 'Rarely',     2, 1, FALSE), ('ao-adhd-18-3', 0, FALSE, 'q-adhd-18', 'Sometimes', 3, 2, FALSE), ('ao-adhd-18-4', 0, FALSE, 'q-adhd-18', 'Often',      4, 3, FALSE), ('ao-adhd-18-5', 0, FALSE, 'q-adhd-18', 'Very often', 5, 4, TRUE)
ON CONFLICT (id) DO NOTHING;

-- Anxiety: 4-point scale (Not at all=0, Several days=1, More than half the days=2, Nearly every day=3)
INSERT INTO answer_option (id, v, d, question_id, text, order_index, score_weight, is_correct) VALUES
    ('ao-anx-01-1', 0, FALSE, 'q-anx-01', 'Not at all',              1, 0, FALSE), ('ao-anx-01-2', 0, FALSE, 'q-anx-01', 'Several days',            2, 1, FALSE), ('ao-anx-01-3', 0, FALSE, 'q-anx-01', 'More than half the days',  3, 2, FALSE), ('ao-anx-01-4', 0, FALSE, 'q-anx-01', 'Nearly every day',          4, 3, TRUE),
    ('ao-anx-02-1', 0, FALSE, 'q-anx-02', 'Not at all',              1, 0, FALSE), ('ao-anx-02-2', 0, FALSE, 'q-anx-02', 'Several days',            2, 1, FALSE), ('ao-anx-02-3', 0, FALSE, 'q-anx-02', 'More than half the days',  3, 2, FALSE), ('ao-anx-02-4', 0, FALSE, 'q-anx-02', 'Nearly every day',          4, 3, TRUE),
    ('ao-anx-03-1', 0, FALSE, 'q-anx-03', 'Not at all',              1, 0, FALSE), ('ao-anx-03-2', 0, FALSE, 'q-anx-03', 'Several days',            2, 1, FALSE), ('ao-anx-03-3', 0, FALSE, 'q-anx-03', 'More than half the days',  3, 2, FALSE), ('ao-anx-03-4', 0, FALSE, 'q-anx-03', 'Nearly every day',          4, 3, TRUE),
    ('ao-anx-04-1', 0, FALSE, 'q-anx-04', 'Not at all',              1, 0, FALSE), ('ao-anx-04-2', 0, FALSE, 'q-anx-04', 'Several days',            2, 1, FALSE), ('ao-anx-04-3', 0, FALSE, 'q-anx-04', 'More than half the days',  3, 2, FALSE), ('ao-anx-04-4', 0, FALSE, 'q-anx-04', 'Nearly every day',          4, 3, TRUE),
    ('ao-anx-05-1', 0, FALSE, 'q-anx-05', 'Not at all',              1, 0, FALSE), ('ao-anx-05-2', 0, FALSE, 'q-anx-05', 'Several days',            2, 1, FALSE), ('ao-anx-05-3', 0, FALSE, 'q-anx-05', 'More than half the days',  3, 2, FALSE), ('ao-anx-05-4', 0, FALSE, 'q-anx-05', 'Nearly every day',          4, 3, TRUE),
    ('ao-anx-06-1', 0, FALSE, 'q-anx-06', 'Not at all',              1, 0, FALSE), ('ao-anx-06-2', 0, FALSE, 'q-anx-06', 'Several days',            2, 1, FALSE), ('ao-anx-06-3', 0, FALSE, 'q-anx-06', 'More than half the days',  3, 2, FALSE), ('ao-anx-06-4', 0, FALSE, 'q-anx-06', 'Nearly every day',          4, 3, TRUE),
    ('ao-anx-07-1', 0, FALSE, 'q-anx-07', 'Not at all',              1, 0, FALSE), ('ao-anx-07-2', 0, FALSE, 'q-anx-07', 'Several days',            2, 1, FALSE), ('ao-anx-07-3', 0, FALSE, 'q-anx-07', 'More than half the days',  3, 2, FALSE), ('ao-anx-07-4', 0, FALSE, 'q-anx-07', 'Nearly every day',          4, 3, TRUE)
ON CONFLICT (id) DO NOTHING;

-- Autism: binary (Disagree=0, Agree=1)
INSERT INTO answer_option (id, v, d, question_id, text, order_index, score_weight, is_correct) VALUES
    ('ao-aut-01-1', 0, FALSE, 'q-aut-01', 'Disagree', 1, 0, FALSE), ('ao-aut-01-2', 0, FALSE, 'q-aut-01', 'Agree', 2, 1, TRUE),
    ('ao-aut-02-1', 0, FALSE, 'q-aut-02', 'Disagree', 1, 0, FALSE), ('ao-aut-02-2', 0, FALSE, 'q-aut-02', 'Agree', 2, 1, TRUE),
    ('ao-aut-03-1', 0, FALSE, 'q-aut-03', 'Disagree', 1, 0, FALSE), ('ao-aut-03-2', 0, FALSE, 'q-aut-03', 'Agree', 2, 1, TRUE),
    ('ao-aut-04-1', 0, FALSE, 'q-aut-04', 'Disagree', 1, 0, FALSE), ('ao-aut-04-2', 0, FALSE, 'q-aut-04', 'Agree', 2, 1, TRUE),
    ('ao-aut-05-1', 0, FALSE, 'q-aut-05', 'Disagree', 1, 0, FALSE), ('ao-aut-05-2', 0, FALSE, 'q-aut-05', 'Agree', 2, 1, TRUE),
    ('ao-aut-06-1', 0, FALSE, 'q-aut-06', 'Disagree', 1, 0, FALSE), ('ao-aut-06-2', 0, FALSE, 'q-aut-06', 'Agree', 2, 1, TRUE),
    ('ao-aut-07-1', 0, FALSE, 'q-aut-07', 'Disagree', 1, 0, FALSE), ('ao-aut-07-2', 0, FALSE, 'q-aut-07', 'Agree', 2, 1, TRUE),
    ('ao-aut-08-1', 0, FALSE, 'q-aut-08', 'Disagree', 1, 0, FALSE), ('ao-aut-08-2', 0, FALSE, 'q-aut-08', 'Agree', 2, 1, TRUE),
    ('ao-aut-09-1', 0, FALSE, 'q-aut-09', 'Disagree', 1, 0, FALSE), ('ao-aut-09-2', 0, FALSE, 'q-aut-09', 'Agree', 2, 1, TRUE),
    ('ao-aut-10-1', 0, FALSE, 'q-aut-10', 'Disagree', 1, 0, FALSE), ('ao-aut-10-2', 0, FALSE, 'q-aut-10', 'Agree', 2, 1, TRUE)
ON CONFLICT (id) DO NOTHING;

-- Bipolar: YES_NO questions (No=0, Yes=1); question 9 uses 4-point severity scale
INSERT INTO answer_option (id, v, d, question_id, text, order_index, score_weight, is_correct) VALUES
    ('ao-bip-01-1', 0, FALSE, 'q-bip-01', 'No', 1, 0, FALSE), ('ao-bip-01-2', 0, FALSE, 'q-bip-01', 'Yes', 2, 1, TRUE),
    ('ao-bip-02-1', 0, FALSE, 'q-bip-02', 'No', 1, 0, FALSE), ('ao-bip-02-2', 0, FALSE, 'q-bip-02', 'Yes', 2, 1, TRUE),
    ('ao-bip-03-1', 0, FALSE, 'q-bip-03', 'No', 1, 0, FALSE), ('ao-bip-03-2', 0, FALSE, 'q-bip-03', 'Yes', 2, 1, TRUE),
    ('ao-bip-04-1', 0, FALSE, 'q-bip-04', 'No', 1, 0, FALSE), ('ao-bip-04-2', 0, FALSE, 'q-bip-04', 'Yes', 2, 1, TRUE),
    ('ao-bip-05-1', 0, FALSE, 'q-bip-05', 'No', 1, 0, FALSE), ('ao-bip-05-2', 0, FALSE, 'q-bip-05', 'Yes', 2, 1, TRUE),
    ('ao-bip-06-1', 0, FALSE, 'q-bip-06', 'No', 1, 0, FALSE), ('ao-bip-06-2', 0, FALSE, 'q-bip-06', 'Yes', 2, 1, TRUE),
    ('ao-bip-07-1', 0, FALSE, 'q-bip-07', 'No', 1, 0, FALSE), ('ao-bip-07-2', 0, FALSE, 'q-bip-07', 'Yes', 2, 1, TRUE),
    ('ao-bip-08-1', 0, FALSE, 'q-bip-08', 'No', 1, 0, FALSE), ('ao-bip-08-2', 0, FALSE, 'q-bip-08', 'Yes', 2, 1, TRUE),
    -- Q9: severity scale
    ('ao-bip-09-1', 0, FALSE, 'q-bip-09', 'No problem',      1, 0, FALSE),
    ('ao-bip-09-2', 0, FALSE, 'q-bip-09', 'Minor problem',   2, 1, FALSE),
    ('ao-bip-09-3', 0, FALSE, 'q-bip-09', 'Moderate problem',3, 2, FALSE),
    ('ao-bip-09-4', 0, FALSE, 'q-bip-09', 'Serious problem', 4, 3, TRUE),
    ('ao-bip-10-1', 0, FALSE, 'q-bip-10', 'No', 1, 0, FALSE), ('ao-bip-10-2', 0, FALSE, 'q-bip-10', 'Yes', 2, 1, TRUE),
    ('ao-bip-11-1', 0, FALSE, 'q-bip-11', 'No', 1, 0, FALSE), ('ao-bip-11-2', 0, FALSE, 'q-bip-11', 'Yes', 2, 1, TRUE),
    ('ao-bip-12-1', 0, FALSE, 'q-bip-12', 'No', 1, 0, FALSE), ('ao-bip-12-2', 0, FALSE, 'q-bip-12', 'Yes', 2, 1, TRUE),
    ('ao-bip-13-1', 0, FALSE, 'q-bip-13', 'No', 1, 0, FALSE), ('ao-bip-13-2', 0, FALSE, 'q-bip-13', 'Yes', 2, 1, TRUE)
ON CONFLICT (id) DO NOTHING;

-- Depression: 4-point scale (Not at all=0, Several days=1, More than half the days=2, Nearly every day=3)
INSERT INTO answer_option (id, v, d, question_id, text, order_index, score_weight, is_correct) VALUES
    ('ao-dep-01-1', 0, FALSE, 'q-dep-01', 'Not at all', 1, 0, FALSE), ('ao-dep-01-2', 0, FALSE, 'q-dep-01', 'Several days', 2, 1, FALSE), ('ao-dep-01-3', 0, FALSE, 'q-dep-01', 'More than half the days', 3, 2, FALSE), ('ao-dep-01-4', 0, FALSE, 'q-dep-01', 'Nearly every day', 4, 3, TRUE),
    ('ao-dep-02-1', 0, FALSE, 'q-dep-02', 'Not at all', 1, 0, FALSE), ('ao-dep-02-2', 0, FALSE, 'q-dep-02', 'Several days', 2, 1, FALSE), ('ao-dep-02-3', 0, FALSE, 'q-dep-02', 'More than half the days', 3, 2, FALSE), ('ao-dep-02-4', 0, FALSE, 'q-dep-02', 'Nearly every day', 4, 3, TRUE),
    ('ao-dep-03-1', 0, FALSE, 'q-dep-03', 'Not at all', 1, 0, FALSE), ('ao-dep-03-2', 0, FALSE, 'q-dep-03', 'Several days', 2, 1, FALSE), ('ao-dep-03-3', 0, FALSE, 'q-dep-03', 'More than half the days', 3, 2, FALSE), ('ao-dep-03-4', 0, FALSE, 'q-dep-03', 'Nearly every day', 4, 3, TRUE),
    ('ao-dep-04-1', 0, FALSE, 'q-dep-04', 'Not at all', 1, 0, FALSE), ('ao-dep-04-2', 0, FALSE, 'q-dep-04', 'Several days', 2, 1, FALSE), ('ao-dep-04-3', 0, FALSE, 'q-dep-04', 'More than half the days', 3, 2, FALSE), ('ao-dep-04-4', 0, FALSE, 'q-dep-04', 'Nearly every day', 4, 3, TRUE),
    ('ao-dep-05-1', 0, FALSE, 'q-dep-05', 'Not at all', 1, 0, FALSE), ('ao-dep-05-2', 0, FALSE, 'q-dep-05', 'Several days', 2, 1, FALSE), ('ao-dep-05-3', 0, FALSE, 'q-dep-05', 'More than half the days', 3, 2, FALSE), ('ao-dep-05-4', 0, FALSE, 'q-dep-05', 'Nearly every day', 4, 3, TRUE),
    ('ao-dep-06-1', 0, FALSE, 'q-dep-06', 'Not at all', 1, 0, FALSE), ('ao-dep-06-2', 0, FALSE, 'q-dep-06', 'Several days', 2, 1, FALSE), ('ao-dep-06-3', 0, FALSE, 'q-dep-06', 'More than half the days', 3, 2, FALSE), ('ao-dep-06-4', 0, FALSE, 'q-dep-06', 'Nearly every day', 4, 3, TRUE),
    ('ao-dep-07-1', 0, FALSE, 'q-dep-07', 'Not at all', 1, 0, FALSE), ('ao-dep-07-2', 0, FALSE, 'q-dep-07', 'Several days', 2, 1, FALSE), ('ao-dep-07-3', 0, FALSE, 'q-dep-07', 'More than half the days', 3, 2, FALSE), ('ao-dep-07-4', 0, FALSE, 'q-dep-07', 'Nearly every day', 4, 3, TRUE),
    ('ao-dep-08-1', 0, FALSE, 'q-dep-08', 'Not at all', 1, 0, FALSE), ('ao-dep-08-2', 0, FALSE, 'q-dep-08', 'Several days', 2, 1, FALSE), ('ao-dep-08-3', 0, FALSE, 'q-dep-08', 'More than half the days', 3, 2, FALSE), ('ao-dep-08-4', 0, FALSE, 'q-dep-08', 'Nearly every day', 4, 3, TRUE),
    ('ao-dep-09-1', 0, FALSE, 'q-dep-09', 'Not at all', 1, 0, FALSE), ('ao-dep-09-2', 0, FALSE, 'q-dep-09', 'Several days', 2, 1, FALSE), ('ao-dep-09-3', 0, FALSE, 'q-dep-09', 'More than half the days', 3, 2, FALSE), ('ao-dep-09-4', 0, FALSE, 'q-dep-09', 'Nearly every day', 4, 3, TRUE)
ON CONFLICT (id) DO NOTHING;

-- PTSD: 5-point scale (Not at all=0, A little bit=1, Moderately=2, Quite a bit=3, Extremely=4)
INSERT INTO answer_option (id, v, d, question_id, text, order_index, score_weight, is_correct) VALUES
    ('ao-pts-01-1', 0, FALSE, 'q-pts-01', 'Not at all', 1, 0, FALSE), ('ao-pts-01-2', 0, FALSE, 'q-pts-01', 'A little bit',  2, 1, FALSE), ('ao-pts-01-3', 0, FALSE, 'q-pts-01', 'Moderately', 3, 2, FALSE), ('ao-pts-01-4', 0, FALSE, 'q-pts-01', 'Quite a bit', 4, 3, FALSE), ('ao-pts-01-5', 0, FALSE, 'q-pts-01', 'Extremely', 5, 4, TRUE),
    ('ao-pts-02-1', 0, FALSE, 'q-pts-02', 'Not at all', 1, 0, FALSE), ('ao-pts-02-2', 0, FALSE, 'q-pts-02', 'A little bit',  2, 1, FALSE), ('ao-pts-02-3', 0, FALSE, 'q-pts-02', 'Moderately', 3, 2, FALSE), ('ao-pts-02-4', 0, FALSE, 'q-pts-02', 'Quite a bit', 4, 3, FALSE), ('ao-pts-02-5', 0, FALSE, 'q-pts-02', 'Extremely', 5, 4, TRUE),
    ('ao-pts-03-1', 0, FALSE, 'q-pts-03', 'Not at all', 1, 0, FALSE), ('ao-pts-03-2', 0, FALSE, 'q-pts-03', 'A little bit',  2, 1, FALSE), ('ao-pts-03-3', 0, FALSE, 'q-pts-03', 'Moderately', 3, 2, FALSE), ('ao-pts-03-4', 0, FALSE, 'q-pts-03', 'Quite a bit', 4, 3, FALSE), ('ao-pts-03-5', 0, FALSE, 'q-pts-03', 'Extremely', 5, 4, TRUE),
    ('ao-pts-04-1', 0, FALSE, 'q-pts-04', 'Not at all', 1, 0, FALSE), ('ao-pts-04-2', 0, FALSE, 'q-pts-04', 'A little bit',  2, 1, FALSE), ('ao-pts-04-3', 0, FALSE, 'q-pts-04', 'Moderately', 3, 2, FALSE), ('ao-pts-04-4', 0, FALSE, 'q-pts-04', 'Quite a bit', 4, 3, FALSE), ('ao-pts-04-5', 0, FALSE, 'q-pts-04', 'Extremely', 5, 4, TRUE),
    ('ao-pts-05-1', 0, FALSE, 'q-pts-05', 'Not at all', 1, 0, FALSE), ('ao-pts-05-2', 0, FALSE, 'q-pts-05', 'A little bit',  2, 1, FALSE), ('ao-pts-05-3', 0, FALSE, 'q-pts-05', 'Moderately', 3, 2, FALSE), ('ao-pts-05-4', 0, FALSE, 'q-pts-05', 'Quite a bit', 4, 3, FALSE), ('ao-pts-05-5', 0, FALSE, 'q-pts-05', 'Extremely', 5, 4, TRUE),
    ('ao-pts-06-1', 0, FALSE, 'q-pts-06', 'Not at all', 1, 0, FALSE), ('ao-pts-06-2', 0, FALSE, 'q-pts-06', 'A little bit',  2, 1, FALSE), ('ao-pts-06-3', 0, FALSE, 'q-pts-06', 'Moderately', 3, 2, FALSE), ('ao-pts-06-4', 0, FALSE, 'q-pts-06', 'Quite a bit', 4, 3, FALSE), ('ao-pts-06-5', 0, FALSE, 'q-pts-06', 'Extremely', 5, 4, TRUE),
    ('ao-pts-07-1', 0, FALSE, 'q-pts-07', 'Not at all', 1, 0, FALSE), ('ao-pts-07-2', 0, FALSE, 'q-pts-07', 'A little bit',  2, 1, FALSE), ('ao-pts-07-3', 0, FALSE, 'q-pts-07', 'Moderately', 3, 2, FALSE), ('ao-pts-07-4', 0, FALSE, 'q-pts-07', 'Quite a bit', 4, 3, FALSE), ('ao-pts-07-5', 0, FALSE, 'q-pts-07', 'Extremely', 5, 4, TRUE),
    ('ao-pts-08-1', 0, FALSE, 'q-pts-08', 'Not at all', 1, 0, FALSE), ('ao-pts-08-2', 0, FALSE, 'q-pts-08', 'A little bit',  2, 1, FALSE), ('ao-pts-08-3', 0, FALSE, 'q-pts-08', 'Moderately', 3, 2, FALSE), ('ao-pts-08-4', 0, FALSE, 'q-pts-08', 'Quite a bit', 4, 3, FALSE), ('ao-pts-08-5', 0, FALSE, 'q-pts-08', 'Extremely', 5, 4, TRUE),
    ('ao-pts-09-1', 0, FALSE, 'q-pts-09', 'Not at all', 1, 0, FALSE), ('ao-pts-09-2', 0, FALSE, 'q-pts-09', 'A little bit',  2, 1, FALSE), ('ao-pts-09-3', 0, FALSE, 'q-pts-09', 'Moderately', 3, 2, FALSE), ('ao-pts-09-4', 0, FALSE, 'q-pts-09', 'Quite a bit', 4, 3, FALSE), ('ao-pts-09-5', 0, FALSE, 'q-pts-09', 'Extremely', 5, 4, TRUE),
    ('ao-pts-10-1', 0, FALSE, 'q-pts-10', 'Not at all', 1, 0, FALSE), ('ao-pts-10-2', 0, FALSE, 'q-pts-10', 'A little bit',  2, 1, FALSE), ('ao-pts-10-3', 0, FALSE, 'q-pts-10', 'Moderately', 3, 2, FALSE), ('ao-pts-10-4', 0, FALSE, 'q-pts-10', 'Quite a bit', 4, 3, FALSE), ('ao-pts-10-5', 0, FALSE, 'q-pts-10', 'Extremely', 5, 4, TRUE),
    ('ao-pts-11-1', 0, FALSE, 'q-pts-11', 'Not at all', 1, 0, FALSE), ('ao-pts-11-2', 0, FALSE, 'q-pts-11', 'A little bit',  2, 1, FALSE), ('ao-pts-11-3', 0, FALSE, 'q-pts-11', 'Moderately', 3, 2, FALSE), ('ao-pts-11-4', 0, FALSE, 'q-pts-11', 'Quite a bit', 4, 3, FALSE), ('ao-pts-11-5', 0, FALSE, 'q-pts-11', 'Extremely', 5, 4, TRUE),
    ('ao-pts-12-1', 0, FALSE, 'q-pts-12', 'Not at all', 1, 0, FALSE), ('ao-pts-12-2', 0, FALSE, 'q-pts-12', 'A little bit',  2, 1, FALSE), ('ao-pts-12-3', 0, FALSE, 'q-pts-12', 'Moderately', 3, 2, FALSE), ('ao-pts-12-4', 0, FALSE, 'q-pts-12', 'Quite a bit', 4, 3, FALSE), ('ao-pts-12-5', 0, FALSE, 'q-pts-12', 'Extremely', 5, 4, TRUE),
    ('ao-pts-13-1', 0, FALSE, 'q-pts-13', 'Not at all', 1, 0, FALSE), ('ao-pts-13-2', 0, FALSE, 'q-pts-13', 'A little bit',  2, 1, FALSE), ('ao-pts-13-3', 0, FALSE, 'q-pts-13', 'Moderately', 3, 2, FALSE), ('ao-pts-13-4', 0, FALSE, 'q-pts-13', 'Quite a bit', 4, 3, FALSE), ('ao-pts-13-5', 0, FALSE, 'q-pts-13', 'Extremely', 5, 4, TRUE),
    ('ao-pts-14-1', 0, FALSE, 'q-pts-14', 'Not at all', 1, 0, FALSE), ('ao-pts-14-2', 0, FALSE, 'q-pts-14', 'A little bit',  2, 1, FALSE), ('ao-pts-14-3', 0, FALSE, 'q-pts-14', 'Moderately', 3, 2, FALSE), ('ao-pts-14-4', 0, FALSE, 'q-pts-14', 'Quite a bit', 4, 3, FALSE), ('ao-pts-14-5', 0, FALSE, 'q-pts-14', 'Extremely', 5, 4, TRUE),
    ('ao-pts-15-1', 0, FALSE, 'q-pts-15', 'Not at all', 1, 0, FALSE), ('ao-pts-15-2', 0, FALSE, 'q-pts-15', 'A little bit',  2, 1, FALSE), ('ao-pts-15-3', 0, FALSE, 'q-pts-15', 'Moderately', 3, 2, FALSE), ('ao-pts-15-4', 0, FALSE, 'q-pts-15', 'Quite a bit', 4, 3, FALSE), ('ao-pts-15-5', 0, FALSE, 'q-pts-15', 'Extremely', 5, 4, TRUE),
    ('ao-pts-16-1', 0, FALSE, 'q-pts-16', 'Not at all', 1, 0, FALSE), ('ao-pts-16-2', 0, FALSE, 'q-pts-16', 'A little bit',  2, 1, FALSE), ('ao-pts-16-3', 0, FALSE, 'q-pts-16', 'Moderately', 3, 2, FALSE), ('ao-pts-16-4', 0, FALSE, 'q-pts-16', 'Quite a bit', 4, 3, FALSE), ('ao-pts-16-5', 0, FALSE, 'q-pts-16', 'Extremely', 5, 4, TRUE),
    ('ao-pts-17-1', 0, FALSE, 'q-pts-17', 'Not at all', 1, 0, FALSE), ('ao-pts-17-2', 0, FALSE, 'q-pts-17', 'A little bit',  2, 1, FALSE), ('ao-pts-17-3', 0, FALSE, 'q-pts-17', 'Moderately', 3, 2, FALSE), ('ao-pts-17-4', 0, FALSE, 'q-pts-17', 'Quite a bit', 4, 3, FALSE), ('ao-pts-17-5', 0, FALSE, 'q-pts-17', 'Extremely', 5, 4, TRUE),
    ('ao-pts-18-1', 0, FALSE, 'q-pts-18', 'Not at all', 1, 0, FALSE), ('ao-pts-18-2', 0, FALSE, 'q-pts-18', 'A little bit',  2, 1, FALSE), ('ao-pts-18-3', 0, FALSE, 'q-pts-18', 'Moderately', 3, 2, FALSE), ('ao-pts-18-4', 0, FALSE, 'q-pts-18', 'Quite a bit', 4, 3, FALSE), ('ao-pts-18-5', 0, FALSE, 'q-pts-18', 'Extremely', 5, 4, TRUE),
    ('ao-pts-19-1', 0, FALSE, 'q-pts-19', 'Not at all', 1, 0, FALSE), ('ao-pts-19-2', 0, FALSE, 'q-pts-19', 'A little bit',  2, 1, FALSE), ('ao-pts-19-3', 0, FALSE, 'q-pts-19', 'Moderately', 3, 2, FALSE), ('ao-pts-19-4', 0, FALSE, 'q-pts-19', 'Quite a bit', 4, 3, FALSE), ('ao-pts-19-5', 0, FALSE, 'q-pts-19', 'Extremely', 5, 4, TRUE),
    ('ao-pts-20-1', 0, FALSE, 'q-pts-20', 'Not at all', 1, 0, FALSE), ('ao-pts-20-2', 0, FALSE, 'q-pts-20', 'A little bit',  2, 1, FALSE), ('ao-pts-20-3', 0, FALSE, 'q-pts-20', 'Moderately', 3, 2, FALSE), ('ao-pts-20-4', 0, FALSE, 'q-pts-20', 'Quite a bit', 4, 3, FALSE), ('ao-pts-20-5', 0, FALSE, 'q-pts-20', 'Extremely', 5, 4, TRUE)
ON CONFLICT (id) DO NOTHING;
