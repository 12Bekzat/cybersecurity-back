package com.example.demo.config;

import com.example.demo.domain.AppUser;
import com.example.demo.domain.Course;
import com.example.demo.domain.Enrollment;
import com.example.demo.domain.Game;
import com.example.demo.domain.GameProgress;
import com.example.demo.domain.Lesson;
import com.example.demo.domain.LessonCompletion;
import com.example.demo.domain.Quiz;
import com.example.demo.domain.QuizAttempt;
import com.example.demo.domain.QuizOption;
import com.example.demo.domain.QuizQuestion;
import com.example.demo.domain.UserRole;
import com.example.demo.repository.AppUserRepository;
import com.example.demo.repository.CourseRepository;
import com.example.demo.repository.EnrollmentRepository;
import com.example.demo.repository.GameProgressRepository;
import com.example.demo.repository.GameRepository;
import com.example.demo.repository.LessonCompletionRepository;
import com.example.demo.repository.QuizAttemptRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.List;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedData(
        AppUserRepository userRepository,
        CourseRepository courseRepository,
        GameRepository gameRepository,
        EnrollmentRepository enrollmentRepository,
        LessonCompletionRepository lessonCompletionRepository,
        QuizAttemptRepository quizAttemptRepository,
        GameProgressRepository gameProgressRepository,
        PasswordEncoder passwordEncoder
    ) {
        return args -> {

            // ── Migration: if existing courses are in Russian, clear and re-seed ──
            if (courseRepository.count() > 0) {
                List<Course> existing = courseRepository.findAllByOrderBySortOrderAsc();
                boolean isRussian = !existing.isEmpty()
                    && !existing.get(0).getTitle().contains("Киберқалқан");
                if (isRussian) {
                    gameProgressRepository.deleteAll();
                    quizAttemptRepository.deleteAll();
                    lessonCompletionRepository.deleteAll();
                    enrollmentRepository.deleteAll();
                    courseRepository.deleteAll();
                    gameRepository.deleteAll();
                }
            }

            // ── Users ──
            if (userRepository.count() == 0) {
                AppUser admin = new AppUser();
                admin.setUsername("admin");
                admin.setPassword(passwordEncoder.encode("Admin123!"));
                admin.setFullName("Платформа әкімшісі");
                admin.setAge(30);
                admin.setCity("Алматы");
                admin.setGradeLevel("қызметкер");
                admin.setRole(UserRole.ADMIN);
                admin.setSafePoints(999);
                admin.setStreakDays(30);
                userRepository.save(admin);

                AppUser student = new AppUser();
                student.setUsername("alina");
                student.setPassword(passwordEncoder.encode("KidSafe123!"));
                student.setFullName("Алина Серік");
                student.setAge(10);
                student.setCity("Қызылорда");
                student.setGradeLevel("4Б");
                student.setRole(UserRole.STUDENT);
                student.setSafePoints(180);
                student.setStreakDays(4);
                userRepository.save(student);
            }

            // ── Courses ──
            if (courseRepository.count() == 0) {
                courseRepository.saveAll(List.of(
                    buildShieldCourse(),
                    buildCyberbullyingCourse(),
                    buildDetectiveCourse(),
                    buildLeaderCourse()
                ));
            }

            // ── Games ──
            deleteGameBySlug(gameRepository, gameProgressRepository, "phishing-radar");
            deleteGameBySlug(gameRepository, gameProgressRepository, "chat-defender");
            upsertInboxDefender(gameRepository);
            upsertTrustSorter(gameRepository);

            // ── Student progress ──
            if (enrollmentRepository.count() == 0) {
                AppUser student = userRepository.findByUsername("alina").orElseThrow();
                Course firstCourse = courseRepository.findAllByOrderBySortOrderAsc().get(0);

                Enrollment enrollment = new Enrollment();
                enrollment.setUser(student);
                enrollment.setCourse(firstCourse);
                enrollment.setCompletedLessonsCount(1);
                enrollment.setPassedQuizzesCount(1);
                enrollment.setProgressPercent(50);
                enrollment.setLastAccessedAt(LocalDateTime.now());
                enrollmentRepository.save(enrollment);

                LessonCompletion completion = new LessonCompletion();
                completion.setUser(student);
                completion.setLesson(firstCourse.getLessons().get(0));
                lessonCompletionRepository.save(completion);

                Quiz quiz = firstCourse.getQuizzes().get(0);
                QuizAttempt attempt = new QuizAttempt();
                attempt.setUser(student);
                attempt.setQuiz(quiz);
                attempt.setScore(3);
                attempt.setMaxScore(4);
                attempt.setPassed(true);
                attempt.setAnswerSummaryJson("{\"seeded\":true}");
                quizAttemptRepository.save(attempt);

                Game game = gameRepository.findAllByOrderByFeaturedDescTitleAsc().get(0);
                GameProgress gameProgress = new GameProgress();
                gameProgress.setUser(student);
                gameProgress.setGame(game);
                gameProgress.setBestScore(82);
                gameProgress.setLastScore(82);
                gameProgress.setCompleted(true);
                gameProgress.setLastPlayedAt(LocalDateTime.now());
                gameProgressRepository.save(gameProgress);
            }
        };
    }

    // ═══════════════════════════════════════════════════════════════
    //  COURSE 1 — Киберқалқанның алғашқы қадамдары
    // ═══════════════════════════════════════════════════════════════
    private Course buildShieldCourse() {
        Course course = course(
            "cyber-shield-basics",
            "Киберқалқанның алғашқы қадамдары",
            "8-11 жастағы балаларға арналған қауіпсіз цифрлық бағыт",
            "Курс мықты құпиясөз құруға, жеке деректерді қорғауға және күмәнді сілтемелерді танып білуге үйретеді.",
            "Бұл бағыт цифрлық қауіпсіздікпен жұмсақ әрі түсінікті таныстырады. Оқушы алдымен аккаунтын қорғауды, кейін жеке деректерді бөліспеуді, содан соң қауіпті сілтемелер мен жалған уәделерді байқауды үйренеді.\n\nӘр сабақта қысқа бейне, нақты жағдайдың талдауы және қолдануға болатын әрекет жоспары бар. Біз қорқытпаймыз, керісінше күнделікті есте сақталатын қауіпсіз әдеттерді қалыптастырамыз.",
            "Бастапқы деңгей",
            "Негіздер",
            "#ff9f6b",
            "Қалқан",
            42,
            true,
            true,
            1
        );

        course.setLessons(List.of(
            lesson(
                "Құпиясөзді дұрыс құру",
                "Ұзақ әрі есте сақталатын құпиясөзді қалай ойлап табуға болатынын үйренеміз.",
                "Құпиясөзді бөлменің кілті сияқты елестет. Өте қарапайым кілтті көшіріп алу оңай, ал күрделірек кілт жақсырақ қорғайды.\n\nСенімді құпиясөз міндетті түрде түсініксіз таңбалар жиыны болмауы керек. Ең жақсысы 3-4 күтпеген сөзден тұратын құпиясөз сөйлемін құру, оған сан немесе белгі қосу. Мұндай нұсқаны есте сақтау жеңіл, ал табу әлдеқайда қиын.\n\nТағы бір маңызды ереже: бір құпиясөзді барлық сервисте қолданба. Бір жерде жария болып кетсе, басқа аккаунттарың да қауіпке ұшырайды.",
                "NetSmartz: The Password Rap",
                "https://www.youtube-nocookie.com/embed/DE5xKaf4E9E",
                "04:10",
                "video",
                "3-4 сөзден тұратын құпиясөз сөйлемін ойлап тап.\nАтыңды, туған күніңді және мектеп нөмірін қолданба.\nҚұпиясөзді чатта ешкімге жіберме.\nҚұпиясөз белгілі болып қалса, оны ересекпен бірге бірден ауыстыр.",
                1
            ),
            lesson(
                "Жеке дерек сыйлық емес",
                "Қандай мәліметті бөгде адамға беруге болмайтынын және неліктен қауіпті екенін түсінеміз.",
                "Интернетте мекенжай, мектеп атауы, телефон нөмірі, құжаттың суреті немесе геолокация секілді ұсақ мәліметтердің өзі бірігіп, сен туралы толық сурет құрауы мүмкін.\n\nЖеке дерекке тек телефон мен мекенжай емес, мектеп рұқсат қағазы, сабақ кестесі, фото ішіндегі көрінетін белгілер де жатады. Алаяқтар дәл осындай ұсақ мәліметтерді жинауды ұнатады.\n\nКез келген нәрсені жіберер алдында өзіңе екі сұрақ қой: мұны көшедегі кез келген адамға көрсетер ме едім? Мұны сенетін ересек адам мақұлдар ма еді? Егер күмән болса, жіберме.",
                "NetSmartzKids: Know the Rules",
                "https://www.youtube-nocookie.com/embed/kO7ObEah6rM",
                "03:35",
                "video",
                "Мекенжайды, телефон нөмірін және құжат фотосын жіберме.\nБейтаныс қосымшаларда геолокацияны өшір.\nФото жіберер алдында артық мәлімет көрініп тұрмағанын тексер.\nБіреу қысым жасаса, әңгімені тоқтатып, ересекке айт.",
                2
            ),
            lesson(
                "Сілтемені баспас бұрын",
                "Күмәнді сілтемені ашпас бұрын кідіріп, тексеруді үйренеміз.",
                "Қауіпті сілтеме көбіне асықтырады: сыйлық ұсынады, бұғаттаймыз деп қорқытады немесе бірден басуды сұрайды. Алаяқтың мақсаты сені ойландырмай әрекет етуге итермелеу.\n\nҚауіпсіз әдет өте қарапайым: тоқта, тексер, сұра. Алдымен хабарламаның кімнен келгенін қара. Мәтінде оғаш қате, түсініксіз домен немесе артық қысым бар ма? Қажет болса, досыңнан не ересектен басқа арна арқылы нақтылап ал.\n\nЕгер сілтеме ашылып кетсе, ештеңе енгізбе, еш файл жүктеме және рұқсат берме. Бірден ересекке айт.",
                "Think Before You Click",
                "https://www.youtube-nocookie.com/embed/ml2bVJf15Bw",
                "03:05",
                "video",
                "«ШҰҒЫЛ» деген хабарламалардағы сілтемені бірден ашпа.\nЖіберушіні басқа арна арқылы тексер.\nБейтаныс сайтқа құпиясөз енгізбе.\nКүмән болса, ересек адамнан көмек сұра.",
                3
            )
        ));

        course.setQuizzes(List.of(
            quiz(
                "Киберқалқанды тексеру",
                "Құпиясөз, жеке дерек және сілтемелер туралы негізгі ережелерді қайталаймыз.",
                70,
                1,
                List.of(
                    question("Қай құпиясөз қауіпсіздеу?",
                        "Ұзын құпиясөз сөйлемі қысқа әрі оңай сөздерден сенімдірек.", 1,
                        option("12345678", false),
                        option("Күн-Жапырақ-17-Ай", true),
                        option("МеніңАтым", false)
                    ),
                    question("Бейтаныс адам мектеп рұқсат қағазының фотосын сұраса не істеу керек?",
                        "Құжаттар мен жеке деректерді бөгде адамға жіберуге болмайды.", 2,
                        option("Бірден жіберу", false),
                        option("Ересекпен ақылдасып, жібермеу", true),
                        option("Тек достарым көрсе болды деп жіберу", false)
                    ),
                    question("«ҚАЗІР БАС!» деген сілтемеге қалай әрекет еткен дұрыс?",
                        "Цифрлық қауіпсіздікте асығыстықтан бұрын кідіріп, тексеру маңызды.", 3,
                        option("Бірден басу", false),
                        option("Хабарламаны достарға тарату", false),
                        option("Тоқтап, жіберушіні тексеру", true)
                    ),
                    question("Бір құпиясөзді барлық сервисте қолдануға бола ма?",
                        "Бір жерден жария болса, қалған аккаунттар да қауіпке түседі.", 4,
                        option("Жоқ, маңызды сервистерде бөлек құпиясөз болғаны дұрыс", true),
                        option("Иә, егер ол ұзын болса жеткілікті", false),
                        option("Тек ойындарға ғана болады", false)
                    )
                )
            )
        ));

        return course;
    }

    // ═══════════════════════════════════════════════════════════════
    //  COURSE 2 — Кибербуллингті тоқтат
    // ═══════════════════════════════════════════════════════════════
    private Course buildCyberbullyingCourse() {
        Course course = course(
            "stop-cyberbullying",
            "Кибербуллингті тоқтат",
            "Шекара, дәлел және көмек сұрау туралы практикалық курс",
            "Курс онлайн әңгіме қауіпті жағдайға айналған сәтті тануға және сабырмен әрекет етуге үйретеді.",
            "Кибербуллинг жай ғана дөрекілік емес. Ол қайталанатын қысым, кемсіту, қорқыту және біреуді күлкі етуге бағытталған әрекеттерден тұрады.\n\nБұл бағытта оқушы қарапайым жанжал мен кибербуллингтің айырмасын көреді, дәлел сақтауды, бос сөз таласына түспеуді және көмек тізбегін дұрыс құруды үйренеді: скриншот, бұғаттау, шағым, ересек адамның көмегі.",
            "Негізгі деңгей",
            "Кибербуллинг",
            "#ff6ea9",
            "Қамқорлық",
            48,
            true,
            true,
            2
        );

        course.setLessons(List.of(
            lesson(
                "Әзіл қашан шектен шығады?",
                "Кибербуллингтің негізгі белгілерін және қайталанатын қысымды байқауды үйренеміз.",
                "Бір реттік жағымсыз сөз де ауыр тиюі мүмкін, бірақ кибербуллинг көбіне қайта-қайта қайталанып, адамды әдейі қорлауға бағытталады. Егер сені үнемі мазақ етсе, қорлайтын мемдер жіберсе немесе басқаларды да қосса, бұл жай әзіл емес.\n\nЕң маңызды өлшем агрессордың сөзі емес, сенің жағдайың: өзіңді қауіпсіз сезінесің бе, әлде үрейленіп қаласың ба? Егер чаттан кейін мазасызданып, аккаунтты өшіргің келсе немесе мектепке барғың келмесе, бұл көмек сұрауға белгі.\n\nМәселені байқау әлсіздік емес. Керісінше, ол әрекетке көшуге мүмкіндік береді.",
                "Pause & Think Online",
                "https://www.youtube-nocookie.com/embed/X_duZ-1LApg",
                "03:20",
                "video",
                "Тек сөзге емес, оның қаншалықты жиі қайталанатынына қара.\nЧаттан кейін мазасыздансаң, оны маңызды белгі деп қабылда.\n«Бұл жай әзіл» деген сөзге бірден сенбе.\nСкриншотты кімге көрсететініңді алдын ала ойла.",
                1
            ),
            lesson(
                "Скриншот, бұғаттау, шағым",
                "Агрессиядан кейінгі алғашқы минуттарда не істеу керегін қадамдап үйренеміз.",
                "Қатты сөз естігенде бірден жауап қайтарғың келуі мүмкін. Бірақ мұндай тартыс көбіне агрессорға тиімді. Қауіпсіз жоспар қысқа: скриншот жаса, бұғатта, шағым түсір, ересекке хабарла.\n\nСкриншот дәлелді сақтау үшін керек. Кейін хабарламалар өшіріліп қалса да, сенде факті қалады. Бұғаттау қысымды азайтады, ал шағым платформаға ереженің бұзылғанын көрсетеді.\n\nХатты бірден өшіріп тастама. Алдымен дәлелді сақтап ал.",
                "It's OK to Tell",
                "https://www.youtube-nocookie.com/embed/T9ibrRecVAU",
                "02:45",
                "video",
                "Алдымен скриншот жаса.\nАгрессорға сол тонда жауап берме.\nПлатформадағы шағым функциясын қолдан.\nСол күні ересек адамға көрсет.",
                2
            ),
            lesson(
                "Досыңа қалай көмектесуге болады?",
                "Кибербуллингке куә болғанда қауіпсіз қолдау көрсету жолдарын үйренеміз.",
                "Егер досыңды ренжітіп жатқанын көрсең, үндемей қалу да жағдайға әсер етеді. Қысқа қолдау сөзінің өзі көп нәрсені өзгертеді.\n\nКөмек көрсету жалғыз батыр болу деген сөз емес. Ең қауіпсіз жол: досыңа жеке жазу, дәлелді бірге сақтау және ересек адамға бірге жүгіну.\n\nҚорлайтын материалды «дәлел үшін» деп әрі қарай таратуға болмайды. Бұл қысымды күшейтеді.",
                "Be a Good Digital Friend",
                "https://www.youtube-nocookie.com/embed/kO7ObEah6rM",
                "03:50",
                "video",
                "Досыңа жеке қолдау білдір.\nҚорлайтын материалды қайта таратпа.\nЕресек адамға бірге баруды ұсын.\nКемсітетін жазбаға лайк та, пікір де қалдырма.",
                3
            )
        ));

        course.setQuizzes(List.of(
            quiz(
                "Кибербуллингке қарсы әрекет",
                "Қысым жағдайында қауіпсіз реакцияны таңдай алатыныңды тексереміз.",
                70,
                1,
                List.of(
                    question("Қай жағдай кибербуллингке көбірек ұқсайды?",
                        "Қайталанатын кемсіту мен қысым жай жанжалдан әлдеқайда қауіпті.", 1,
                        option("Ойын ережесі жайлы бір реттік дау", false),
                        option("Бір баланы үнемі мазақ ететін хабарламалар мен мемдер", true),
                        option("Чаттағы дыбысты өшіруді сұрау", false)
                    ),
                    question("Чатта қорлағаннан кейінгі алғашқы қауіпсіз қадам қандай?",
                        "Ең әуелі дәлелді сақтау керек, ал сөз таласына араласпау маңызды.", 2,
                        option("Қаттырақ жауап беру", false),
                        option("Скриншот жасап, бұғаттау", true),
                        option("Хатты бірден өшіріп тастау", false)
                    ),
                    question("Досың кибербуллингті көрсе, не істегені дұрыс?",
                        "Қолдау мен ересекке жүгіну үндемей қалудан жақсырақ көмектеседі.", 3,
                        option("Жәбірленушіні қолдап, ересекке бірге бару", true),
                        option("Ештеңе болмағандай үндемеу", false),
                        option("Хатты бүкіл сыныпқа тарату", false)
                    ),
                    question("Неге хатты бірден өшірмеу керек?",
                        "Дәлелсіз агрессорды тоқтату қиындайды.", 4,
                        option("Скриншот дәлелді сақтап қалады", true),
                        option("Чат әдемірек көрінеді", false),
                        option("Қосымша рұқсат етпейді", false)
                    )
                )
            )
        ));

        return course;
    }

    // ═══════════════════════════════════════════════════════════════
    //  COURSE 3 — Интернет-детектив
    // ═══════════════════════════════════════════════════════════════
    private Course buildDetectiveCourse() {
        Course course = course(
            "internet-detective",
            "Интернет-детектив",
            "Фейк, сыйлық-тұзақ және цифрлық ізді тануға арналған бағыт",
            "Бұл курс жалған аккаунттарды, күмәнді сыйлықтарды және интернеттегі ізді байқап жүруге үйретеді.",
            "Интернет жылтыр уәделерді жақсы көреді: сыйлық, жеңіс, сирек скин, құпия акция. Бірақ дәл осы тартымдылықтың артында алдау жатуы мүмкін.\n\nБұл бағытта оқушы жалған дос, фейк ұтыс және цифрлық із секілді сценарийлерді талдайды. Соңында тоқтау, дереккөзді тексеру және ештеңені асығыс жібермеу дағдыларын бекітеді.",
            "Негізгі деңгей",
            "Фейк пен фишинг",
            "#59d1b3",
            "Детектив",
            45,
            true,
            false,
            3
        );

        course.setLessons(List.of(
            lesson(
                "Жалған дос",
                "Таныс адамның атын жамылған аккаунтты қалай тануға болатынын үйренеміз.",
                "Жалған аккаунт көбіне таныс адамның аты-жөнін, суретін және сөйлеу мәнерін көшіріп алады. Бірақ мұқият қарасаң, ұсақ айырмашылықтар байқалады: бос профиль, аз жазба, күмәнді тіркелу күні немесе бірден бірдеңе сұрауы.\n\nЕгер хабарлама досыңнан келгендей көрінсе де, оны басқа арна арқылы тексеруге болады. Нағыз дос сақтыққа ренжімейді.\n\nАватарға емес, тексеруге сен.",
                "Know the Rules",
                "https://www.youtube-nocookie.com/embed/kO7ObEah6rM",
                "03:15",
                "video",
                "Профильдің қашан ашылғанын және қаншалықты толтырылғанын қара.\nДосыңнан басқа байланыс арнасы арқылы нақтыла.\nРастау кодтарын ешкімге жіберме.\nТек таныс фотосы бар екеніне сеніп қалма.",
                1
            ),
            lesson(
                "Тым жақсы сыйлыққа сенбе",
                "Тегін бонус, сирек скин және жалған ұтыс схемаларын танимыз.",
                "«Тегін» деген сөз абайлықты әлсіретіп, қызығушылықты күшейтеді. Егер біреу күмәнді сайтқа кіріп, аккаунтыңмен кіруді немесе форма толтыруды сұраса, бұл көбіне тұзақ болады.\n\nШынайы платформалар құпиясөзді кездейсоқ форма арқылы сұрамайды және «тек бес минут» деп асықтырмайды.\n\nКез келген тым жомарт ұсынысты ресми сайтпен салыстыр, домен атауын тексер және ересекпен ақылдас.",
                "Think Before You Click",
                "https://www.youtube-nocookie.com/embed/ml2bVJf15Bw",
                "03:02",
                "video",
                "Тексерілмеген сыйлыққа сақ бол.\nБонус үшін құпиясөз енгізбе.\nСілтемені ресми сайтпен салыстыр.\nСені асықтырса, бұл қауіпті белгі болуы мүмкін.",
                2
            ),
            lesson(
                "Цифрлық із",
                "Жариялаған нәрсең интернетте ұзақ сақталуы мүмкін екенін түсінеміз.",
                "Фото, пікір, репост, лақап ат және лайктың бәрі цифрлық ізді құрайды. Пост өшірілсе де, біреу оның көшірмесін сақтап қалуы мүмкін.\n\nЦифрлық із тек қауіпсіздікке емес, беделге де әсер етеді. Сыпайы сөйлеу, шекараны құрметтеу және ұқыпты әрекет сен туралы жақсы әсер қалдырады.\n\nЖарияламас бұрын өзіңе сұрақ қой: бұл маған не басқа адамға зиян тигізбей ме?",
                "Pause & Think Online",
                "https://www.youtube-nocookie.com/embed/X_duZ-1LApg",
                "03:18",
                "video",
                "Постың уақыт өте қалай көрінетінін ойла.\nБасқа адамның суретін рұқсатсыз жариялама.\nЕресекке көрсетуге ұялатын нәрсені жүктеме.\nМақтануға болатын цифрлық із қалдыр.",
                3
            )
        ));

        course.setQuizzes(List.of(
            quiz(
                "Интернет-детектив сынағы",
                "Фейк пен цифрлық тәуекелдерді қаншалықты жақсы байқайтыныңды тексереміз.",
                70,
                1,
                List.of(
                    question("Шынымен досың жазып тұрғанын қалай тексерген дұрыс?",
                        "Басқа арна арқылы нақтылау аватарға сене салудан қауіпсіз.", 1,
                        option("Тек аватарына қарап сену", false),
                        option("Қоңырау шалу немесе басқа қосымшада жазу", true),
                        option("Бірден код жіберу", false)
                    ),
                    question("Жалған ұтыстың ең жиі белгісі қандай?",
                        "Асықтыру мен құпиясөз сұрау қауіпті белгілердің бірі.", 2,
                        option("Ұзақ түсіндірме", false),
                        option("«2 минутта сыйлық ал, құпиясөзіңді енгіз» деген хабарлама", true),
                        option("Ресми сайттағы хабарландыру", false)
                    ),
                    question("Цифрлық із деген не?",
                        "Бұл интернетте адам өзі туралы қалдыратын ақпараттың жиынтығы.", 3,
                        option("Тек электрондық пошта мекенжайы", false),
                        option("Интернеттегі барлық жазба, пікір, фото және әрекет", true),
                        option("Тек ойын никнеймі", false)
                    ),
                    question("Неге өзгенің фотосын рұқсатсыз жариялауға болмайды?",
                        "Бұл жеке шекараны бұзады және жанжал мен буллингке әкелуі мүмкін.", 4,
                        option("Себебі фото тез өшіп кетеді", false),
                        option("Себебі бұл шекараны бұзады", true),
                        option("Себебі лайк аз жиналады", false)
                    )
                )
            )
        ));

        return course;
    }

    // ═══════════════════════════════════════════════════════════════
    //  COURSE 4 — Цифрлық көшбасшы зертханасы
    // ═══════════════════════════════════════════════════════════════
    private Course buildLeaderCourse() {
        Course course = course(
            "digital-leader-lab",
            "Цифрлық көшбасшы зертханасы",
            "Интернетте қауіпсіз орта құруға дайын жасөспірімдерге арналған курс",
            "Бұл бағыт жекелік, сыпайы қарым-қатынас және отбасылық қауіпсіздік жоспары туралы.",
            "Қорғанудың негізгі ережелерін білгеннен кейін келесі қадам басталады: тек өзіңді қорғау емес, айналаңдағы цифрлық ортаны да жақсарту.\n\nКурс үш маңызды дағдыны дамытады: құрметпен пікір білдіру, жекелікті баптау және отбасы не команда ішінде ортақ қауіпсіздік жоспарын құру.",
            "Жетілдірілген деңгей",
            "Көшбасшылық",
            "#7f5cff",
            "Зертхана",
            50,
            true,
            false,
            4
        );

        course.setLessons(List.of(
            lesson(
                "Усыз пікір жазу",
                "Өз қадіріңді де, өзгенің қадірін де сақтай отырып пікірталас жүргізуді үйренеміз.",
                "Экранның ар жағында тірі адам отырғанын интернетте ұмытып кету оңай. Сол себепті пікірлер шынайы әңгімеден де қатқыл болып кетеді.\n\nЦифрлық көшбасшы келіспесе де, келемежсіз және қорламай сөйлейді. «Мен бұған басқаша қараймын», «Фактілерді бірге қарайық», «Маған мұндай тон ұнамайды» деген тіркестер шекараны сақтауға көмектеседі.\n\nЕгер диалог тым қызса, ең дұрыс шешім кейде кідіріс жасау болады.",
                "Pause & Think Online",
                "https://www.youtube-nocookie.com/embed/X_duZ-1LApg",
                "03:20",
                "video",
                "Келемеж тілімен жазба.\nФактіні талқыла, адамды емес.\nТон нашарласа, шекара қой немесе диалогтан шық.\nӨзгені көпшілік алдында ұялтуға қатыспа.",
                1
            ),
            lesson(
                "Жекелік баптаулары",
                "Профиль, фото және хат алмасуға кім қол жеткізе алатынын басқаруды үйренеміз.",
                "Жекелік дегеніміз қорқу емес, есікті өзің баптау. Профильді бәріне бірдей ашық ұстау міндет емес.\n\nЖаңа қосымшаларды орнатқаннан кейін олардың қандай рұқсат сұрайтынын тексер. Кейбір сервистерге камера, микрофон, байланыстар тізімі немесе геолокация шын мәнінде қажет болмауы мүмкін.\n\nАйына бір рет кішігірім тексеріс жасап тұр: профиліңді кім көреді, қандай құрылғылар кіріп тұр және құпиясөзді жаңарту керек пе.",
                "Know the Rules",
                "https://www.youtube-nocookie.com/embed/kO7ObEah6rM",
                "03:35",
                "video",
                "Профильді бөгде адамдардан жап.\nҚосымшалардың рұқсаттарын тексер.\nЕскі құрылғыларды аккаунттан шығар.\nАйына бір рет баптауларды қарап шық.",
                2
            ),
            lesson(
                "Отбасылық қауіпсіздік жоспары",
                "Бұзу, буллинг немесе күмәнді хабарлама кезінде не істейтінімізді алдын ала келісеміз.",
                "Қауіпсіздік тек тыйыммен емес, түсінікті жоспармен жақсы жұмыс істейді. Мысалы: қорқыту келсе, скриншот жасаймыз және ересекке айтамыз; ақша не код сұралса, ешкім бірден жауап бермейді; аккаунт бұзылса, бірден құпиясөзді ауыстырамыз.\n\nСтресс кезінде ойлап табудан гөрі алдын ала келісілген жоспар әлдеқайда тиімді. Бала жалғыз қалмайды және не істеу керегін тезірек есіне түсіреді.\n\nМұндай жоспарды қағазда да, жазбада да сақтауға болады. Ең бастысы, ол қысқа, түсінікті және үнемі жаңартылып тұруы керек.",
                "Think Before You Click",
                "https://www.youtube-nocookie.com/embed/ml2bVJf15Bw",
                "03:05",
                "video",
                "Алдымен кімге хабарласатыныңды келісіп ал.\nБұзу мен буллинг кезіндегі қадамдарды жазып қой.\nЖоспарды бірнеше ай сайын жаңарт.\nЕрежелерді қысқа әрі түсінікті ет.",
                3
            )
        ));

        course.setQuizzes(List.of(
            quiz(
                "Цифрлық көшбасшы тесті",
                "Интернеттегі жауапкершілік пен жекелік дағдыларын тексереміз.",
                70,
                1,
                List.of(
                    question("Цифрлық көшбасшы дөрекі пікірге қалай жауап береді?",
                        "Ол шекара қояды немесе әңгімені тоқтатады, жанжалды ушықтырмайды.", 1,
                        option("Одан да қаттырақ жазады", false),
                        option("Шекара қойып, сабырмен жауап береді немесе тоқтатады", true),
                        option("Барлық достарын араластырады", false)
                    ),
                    question("Қосымша рұқсаттарын неге тексеру керек?",
                        "Кей қосымша артық қолжетімділік сұрауы мүмкін.", 2,
                        option("Себебі барлық рұқсат әрқашан пайдалы", false),
                        option("Себебі қосымшаға қажеттен көп дерек беріп қоюың мүмкін", true),
                        option("Себебі бұл интернетті тездетеді", false)
                    ),
                    question("Отбасыға не үшін цифрлық қауіпсіздік жоспары қажет?",
                        "Алаңдаған сәтте дайын жоспар жылдам және сабырмен әрекет етуге көмектеседі.", 3,
                        option("Тек телефонды шектеу үшін", false),
                        option("Қауіпті жағдайда кім не істейтінін алдын ала білу үшін", true),
                        option("Қосымшаларды көбірек орнату үшін", false)
                    ),
                    question("Айына бір рет не істеген пайдалы?",
                        "Жекелік пен кіру баптауларын тексеру аккаунтты ретте ұстайды.", 4,
                        option("Барлық құпиясөзді достармен салыстыру", false),
                        option("Жекелік баптаулары мен кірген құрылғыларды тексеру", true),
                        option("Барлық постты өшіріп тастау", false)
                    )
                )
            )
        ));

        return course;
    }

    // ═══════════════════════════════════════════════════════════════
    //  GAME — Пошта қалқаны (Inbox Defender)
    // ═══════════════════════════════════════════════════════════════
    private Game buildInboxDefender() {
        Game game = new Game();
        game.setSlug("inbox-defender");
        game.setTitle("Пошта қалқаны");
        game.setDescription("Хаттарды оқып, фишинг белгілерін тап та дұрыс шешім қабылда.");
        game.setInstructions("Күдікті белгілерді белгіле, соңында \"Қауіпсіз\" немесе \"Фишинг\" деп таңда. Әр раундтан кейін түсіндірме беріледі.");
        game.setGameType("inbox-defender");
        game.setDifficulty("Орташа");
        game.setAccentColor("#1d67de");
        game.setRewardPoints(60);
        game.setEstimatedMinutes(7);
        game.setThumbnailLabel("MAIL");
        game.setPublished(true);
        game.setFeatured(false);
        game.setContentJson("""
            {
              "version": "inbox-defender-v1",
              "rounds": [
                {
                  "id": "r1",
                  "fromName": "Мектеп әкімшілігі",
                  "fromEmail": "admin@school.kz",
                  "timeLabel": "09:10",
                  "subject": "Ертеңгі экскурсия туралы",
                  "body": "Сәлем! Ертең 10:00-де жиналамыз. Ақпаратты тек мектеп арнасы арқылы жібереміз.",
                  "linkText": "Кесте",
                  "linkUrl": "https://school.kz/trip/schedule",
                  "isPhish": false,
                  "clues": [
                    { "id": "domain-ok", "text": "Домен мектептікі (school.kz)", "isSuspicious": false },
                    { "id": "no-secret", "text": "Құпиясөз немесе SMS код сұрамайды", "isSuspicious": false },
                    { "id": "calm", "text": "Асықтырмайды, қорқытпайды", "isSuspicious": false },
                    { "id": "official", "text": "Ақпарат мектеп арнасымен сәйкес", "isSuspicious": false }
                  ],
                  "explain": "Хат сабырлы, жеке дерек сұрамайды және мектеп доменінен келген."
                },
                {
                  "id": "r2",
                  "fromName": "Ойын қолдауы",
                  "fromEmail": "support@game-prizes.ru",
                  "timeLabel": "10:02",
                  "subject": "Сен жеңдің! Сыйлығыңды алу үшін кір",
                  "body": "Құттықтаймыз! Сыйлығың дайын. Тезірек кіріп, аккаунтыңды раста.",
                  "linkText": "Сыйлықты алу",
                  "linkUrl": "http://game-prizes.ru/login?bonus=1",
                  "isPhish": true,
                  "clues": [
                    { "id": "weird-domain", "text": "Бейтаныс домен", "isSuspicious": true },
                    { "id": "rush", "text": "Асықтырады: \"тезірек\"", "isSuspicious": true },
                    { "id": "verify", "text": "Аккаунтты \"раста\" дейді", "isSuspicious": true },
                    { "id": "gift", "text": "Тегін сыйлық уәде етеді", "isSuspicious": true }
                  ],
                  "explain": "Тегін сыйлық, асықтыру және бейтаныс домен фишингке ұқсайды."
                },
                {
                  "id": "r3",
                  "fromName": "Google Security",
                  "fromEmail": "no-reply@goog1e.com",
                  "timeLabel": "12:25",
                  "subject": "Қауіп: аккаунтың бұғатталады",
                  "body": "Біз күмәнді кіруді байқадық. 15 минут ішінде құпиясөзіңді жаңарт, әйтпесе аккаунт жабылады.",
                  "linkText": "Құпиясөзді жаңарту",
                  "linkUrl": "https://goog1e.com/reset",
                  "isPhish": true,
                  "clues": [
                    { "id": "lookalike", "text": "Домен ұқсас, бірақ дұрыс емес (goog1e.com)", "isSuspicious": true },
                    { "id": "threat", "text": "Қорқытады: \"жабылады\"", "isSuspicious": true },
                    { "id": "timer", "text": "Қысқа уақыт береді", "isSuspicious": true },
                    { "id": "generic", "text": "Сені атымен атамайды", "isSuspicious": false }
                  ],
                  "explain": "Ұқсас домен, қорқыту және таймер фишинг белгілері."
                }
              ]
            }
            """);
        return game;
    }

    private void deleteGameBySlug(GameRepository gameRepository, GameProgressRepository gameProgressRepository, String slug) {
        gameRepository.findBySlug(slug).ifPresent(game -> {
            gameProgressRepository.deleteAllByGameId(game.getId());
            gameRepository.delete(game);
        });
    }

    private void upsertInboxDefender(GameRepository gameRepository) {
        Game game = gameRepository.findBySlug("inbox-defender").orElseGet(Game::new);
        game.setSlug("inbox-defender");
        game.setTitle("Пошта қалқаны");
        game.setDescription("Хаттарды оқып, фишинг белгілерін тап та дұрыс шешім қабылда.");
        game.setInstructions("Күдікті белгілерді белгіле, соңында \"Қауіпсіз\" немесе \"Фишинг\" деп таңда. Әр раундтан кейін түсіндірме беріледі.");
        game.setGameType("inbox-defender");
        game.setDifficulty("Орташа");
        game.setAccentColor("#1d67de");
        game.setRewardPoints(60);
        game.setEstimatedMinutes(7);
        game.setThumbnailLabel("MAIL");
        game.setPublished(true);
        game.setFeatured(true);
        game.setContentJson("""
            {
              "version": "inbox-defender-v1",
              "rounds": [
                {
                  "id": "r1",
                  "fromName": "Мектеп әкімшілігі",
                  "fromEmail": "admin@school.kz",
                  "timeLabel": "09:10",
                  "subject": "Ертеңгі экскурсия туралы",
                  "body": "Сәлем! Ертең 10:00-де жиналамыз. Ақпаратты тек мектеп арнасы арқылы жібереміз.",
                  "linkText": "Кесте",
                  "linkUrl": "https://school.kz/trip/schedule",
                  "isPhish": false,
                  "clues": [
                    { "id": "domain-ok", "text": "Домен мектептікі (school.kz)", "isSuspicious": false },
                    { "id": "no-secret", "text": "Құпиясөз немесе SMS код сұрамайды", "isSuspicious": false },
                    { "id": "calm", "text": "Асықтырмайды, қорқытпайды", "isSuspicious": false },
                    { "id": "official", "text": "Ақпарат мектеп арнасымен сәйкес", "isSuspicious": false }
                  ],
                  "explain": "Хат сабырлы, жеке дерек сұрамайды және мектеп доменінен келген."
                },
                {
                  "id": "r2",
                  "fromName": "Ойын қолдауы",
                  "fromEmail": "support@game-prizes.ru",
                  "timeLabel": "10:02",
                  "subject": "Сен жеңдің! Сыйлығыңды алу үшін кір",
                  "body": "Құттықтаймыз! Сыйлығың дайын. Тезірек кіріп, аккаунтыңды раста.",
                  "linkText": "Сыйлықты алу",
                  "linkUrl": "http://game-prizes.ru/login?bonus=1",
                  "isPhish": true,
                  "clues": [
                    { "id": "weird-domain", "text": "Бейтаныс домен", "isSuspicious": true },
                    { "id": "rush", "text": "Асықтырады: \u0022тезірек\u0022", "isSuspicious": true },
                    { "id": "verify", "text": "Аккаунтты \u0022раста\u0022 дейді", "isSuspicious": true },
                    { "id": "gift", "text": "Тегін сыйлық уәде етеді", "isSuspicious": true }
                  ],
                  "explain": "Тегін сыйлық, асықтыру және бейтаныс домен фишингке ұқсайды."
                },
                {
                  "id": "r3",
                  "fromName": "Google Security",
                  "fromEmail": "no-reply@goog1e.com",
                  "timeLabel": "12:25",
                  "subject": "Қауіп: аккаунтың бұғатталады",
                  "body": "Біз күмәнді кіруді байқадық. 15 минут ішінде құпиясөзіңді жаңарт, әйтпесе аккаунт жабылады.",
                  "linkText": "Құпиясөзді жаңарту",
                  "linkUrl": "https://goog1e.com/reset",
                  "isPhish": true,
                  "clues": [
                    { "id": "lookalike", "text": "Домен ұқсас, бірақ дұрыс емес (goog1e.com)", "isSuspicious": true },
                    { "id": "threat", "text": "Қорқытады: \u0022жабылады\u0022", "isSuspicious": true },
                    { "id": "timer", "text": "Қысқа уақыт береді", "isSuspicious": true },
                    { "id": "generic", "text": "Сені атымен атамайды", "isSuspicious": false }
                  ],
                  "explain": "Ұқсас домен, қорқыту және таймер фишинг белгілері."
                }
              ]
            }
            """);
        gameRepository.save(game);
    }

    private void upsertTrustSorter(GameRepository gameRepository) {
        Game game = gameRepository.findBySlug("trust-sorter").orElseGet(Game::new);
        game.setSlug("trust-sorter");
        game.setTitle("Сенім сүзгісі");
        game.setDescription("Карталарды екі себетке бөл: \"Доверять\" немесе \"Не доверять\". Әр ойында 10 кездейсоқ жағдай шығады.");
        game.setInstructions("Әр картаны оқып, қай себетке жататынын таңда. Барлығын бөлген соң \"Тексеру\" бас. Соңында нәтиже шығады және аккаунтқа кірсең рекорд сақталады.");
        game.setGameType("trust-sorter");
        game.setDifficulty("Орташа");
        game.setAccentColor("#11a57a");
        game.setRewardPoints(55);
        game.setEstimatedMinutes(5);
        game.setThumbnailLabel("TRUST");
        game.setPublished(true);
        game.setFeatured(true);
        game.setContentJson("""
            {
              "type": "trust-sorter",
              "scenarios": [
                { "id": "t1", "text": "SMS-кодты жібер", "verdict": "no_trust", "why": "SMS-код, растау коды және құпиясөз ешкімге берілмейді." },
                { "id": "t2", "text": "Құпиясөзді сұрады", "verdict": "no_trust", "why": "Қолдау қызметі де құпиясөзді сұрамайды." },
                { "id": "t3", "text": "Тез! 5 минутта бұғатталады", "verdict": "no_trust", "why": "Асықтыру мен қорқыту фишингтің жиі белгісі." },
                { "id": "t4", "text": "Ресми домен: school.kz", "verdict": "trust", "why": "Таныс ресми домен көбіне қауіпсіз, бірақ бәрібір тексер." },
                { "id": "t5", "text": "Тегін сыйлық уәде етті", "verdict": "no_trust", "why": "Тегін сыйлықпен алдау жиі кездеседі." },
                { "id": "t6", "text": "Бейтаныс домен: game-prizes.ru", "verdict": "no_trust", "why": "Күмәнді домендерден келген сілтемеге кірме." },
                { "id": "t7", "text": "Ересекке көрсет", "verdict": "trust", "why": "Күмән болса, сенімді ересекке көрсету қауіпсіз." },
                { "id": "t8", "text": "Сілтемені баспай тұрып тексер", "verdict": "trust", "why": "Алдымен тексеру қауіпсіз әдет." },
                { "id": "t9", "text": "Жеке чатта құпия сөйлесейік", "verdict": "no_trust", "why": "Жасырын әңгімеге шақыру қауіпті болуы мүмкін." },
                { "id": "t10", "text": "Таныс досыңнан қысқа хабар", "verdict": "trust", "why": "Таныс адам болса да күмәнді өтініш болса тексер." },

                { "id": "t11", "text": "Банк картасының нөмірін енгіз", "verdict": "no_trust", "why": "Қаржы деректерін бейтаныс сайтқа енгізбе." },
                { "id": "t12", "text": "Профильді жабық қыл", "verdict": "trust", "why": "Жекелік баптауы артық ақпаратты қорғайды." },
                { "id": "t13", "text": "Бейтаныс файлды жүктеп ал", "verdict": "no_trust", "why": "Файл ішінде вирус немесе зиянды бағдарлама болуы мүмкін." },
                { "id": "t14", "text": "Скриншот жібер", "verdict": "no_trust", "why": "Скриншотта жеке дерек көрініп қалуы мүмкін." },
                { "id": "t15", "text": "Екі факторлы қорғанысты қос", "verdict": "trust", "why": "2FA аккаунтты жақсы қорғайды." },
                { "id": "t16", "text": "Күмәнді QR-кодты сканерле", "verdict": "no_trust", "why": "QR арқылы фишинг-сілтеме ашылып кетуі мүмкін." },
                { "id": "t17", "text": "Қосымшаның рұқсаттарын тексер", "verdict": "trust", "why": "Артық рұқсаттар қауіпті болуы мүмкін, тексеріп отыр." },
                { "id": "t18", "text": "Ойын чатында мекенжай сұрады", "verdict": "no_trust", "why": "Мекенжай, мектеп, телефон сияқты жеке ақпаратты берме." },
                { "id": "t19", "text": "Хабарламаны ата-анаңа айт", "verdict": "trust", "why": "Қауіпті болса, ересекке айту дұрыс шешім." },
                { "id": "t20", "text": "Бейтаныс аккаунттың достық сұранысын қабылда", "verdict": "no_trust", "why": "Бейтаныс аккаунттар жалған болуы мүмкін." },

                { "id": "t21", "text": "Сілтемеде қате жазылған атау: g00gle.com", "verdict": "no_trust", "why": "Ұқсас домендер алдау үшін қолданылады." },
                { "id": "t22", "text": "Мектептің ресми чаты арқылы хабарлама", "verdict": "trust", "why": "Ресми арналар сенімдірек, бірақ бәрібір мән бер." },
                { "id": "t23", "text": "Құпия сөз: 123456", "verdict": "no_trust", "why": "Өте әлсіз құпиясөз. Күрделі құпиясөз таңда." },
                { "id": "t24", "text": "Құпиясөз менеджерін қолдан", "verdict": "trust", "why": "Құпиясөздерді қауіпсіз сақтауға көмектеседі." },
                { "id": "t25", "text": "Күмәнді хабарламаны репорт жаса", "verdict": "trust", "why": "Репорт жасау қауіпті контентті азайтады." },
                { "id": "t26", "text": "Кибербуллинг болса, дәлелді сақта", "verdict": "trust", "why": "Скриншот/хат алмасуды сақтап, ересекке көрсет." },
                { "id": "t27", "text": "Кибербуллингті әзіл деп қабылда", "verdict": "no_trust", "why": "Зорлықты нормализациялама. Көмек сұра." },
                { "id": "t28", "text": "Белгісіз сілтемені достарыңа жібер", "verdict": "no_trust", "why": "Басқаларды да қауіпке итермелейді." },
                { "id": "t29", "text": "Құрылғыны және қосымшаларды жаңарт", "verdict": "trust", "why": "Жаңарту қауіпсіздік осалдықтарын жабады." },
                { "id": "t30", "text": "Ашық Wi-Fi арқылы төлем жаса", "verdict": "no_trust", "why": "Ашық желіде дерек ұсталып қалуы мүмкін." },

                { "id": "t31", "text": "Сайтта HTTPS бар-жоғын тексер", "verdict": "trust", "why": "HTTPS қорғайды, бірақ бәрібір адрес пен мазмұнға қара." },
                { "id": "t32", "text": "Бірдей құпиясөзді барлық жерде қолдан", "verdict": "no_trust", "why": "Бір аккаунт бұзылса, қалғаны да қауіпке түседі." },
                { "id": "t33", "text": "Күмәнді болса, ашпай жап", "verdict": "trust", "why": "Күдік туса, ашпай тоқтаған дұрыс." },
                { "id": "t34", "text": "Файл кеңейтімін тексер: .exe", "verdict": "trust", "why": "Күмәнді кеңейтімдерді ашпа, ересекпен тексер." },
                { "id": "t35", "text": "Бейтаныс адам фото сұрады", "verdict": "no_trust", "why": "Жеке фотоны бейтанысқа жіберме." },
                { "id": "t36", "text": "Экран құлпын қос (PIN/FaceID)", "verdict": "trust", "why": "Телефон жоғалса да деректер қорғалады." },
                { "id": "t37", "text": "Жеке деректерді комментке жаз", "verdict": "no_trust", "why": "Қоғамдық жерде жеке ақпаратты жариялама." },
                { "id": "t38", "text": "Күмәнді кіру болса, парольді ауыстыр", "verdict": "trust", "why": "Құпиясөзді ауыстыру және 2FA қосу маңызды." },
                { "id": "t39", "text": "Онлайн таныспен жалғыз кездесуге бар", "verdict": "no_trust", "why": "Онлайн таныспен кездесу қауіпті болуы мүмкін." },
                { "id": "t40", "text": "Мұғалімнен сынып жиналысы туралы хабар", "verdict": "trust", "why": "Ресми хабарлама болса, қауіпсіз болуы мүмкін." },

                { "id": "t41", "text": "Бейтаныс адам геолокация сұрады", "verdict": "no_trust", "why": "Орналасқан жеріңді бейтанысқа жіберме." },
                { "id": "t42", "text": "Поштадағы қосымшаны (.apk) орнат", "verdict": "no_trust", "why": "Күмәнді файлдар зиянды болуы мүмкін. Тек ресми дүкеннен орнат." },
                { "id": "t43", "text": "Қолданбаны тек ресми дүкеннен жүкте", "verdict": "trust", "why": "Ресми дүкенде тексеріс көбірек болады." },
                { "id": "t44", "text": "Жалған аккаунтты блокта", "verdict": "trust", "why": "Блоктау және шағымдану қауіпсіз." },
                { "id": "t45", "text": "Сен ұттың! Жеке дерегіңді толтыр", "verdict": "no_trust", "why": "Ұтыс сылтауымен дерек жинау жиі алдау." },
                { "id": "t46", "text": "Ата-анамен қауіпсіздік ережесін келісіп ал", "verdict": "trust", "why": "Ереже болса, қиын жағдайда не істеу оңай." },
                { "id": "t47", "text": "Белгісіз контактқа номеріңді бер", "verdict": "no_trust", "why": "Телефон нөмірі де жеке дерек." },
                { "id": "t48", "text": "Күмәнді хабарды басқа арнамен тексер (қоңырау/офлайн)", "verdict": "trust", "why": "Басқа жолмен растау алдауды азайтады." },
                { "id": "t49", "text": "Күрделі құпиясөз: Күн-Жапырақ-17-Ай", "verdict": "trust", "why": "Ұзын әрі аралас құпиясөз мықтырақ." },
                { "id": "t50", "text": "Құпиясөзді чатқа жазып жібер", "verdict": "no_trust", "why": "Чатта құпиясөз сақталып қалуы мүмкін." },

                { "id": "t51", "text": "Күмәнді сайтта 'кіру үшін қайта логин' дейді", "verdict": "no_trust", "why": "Жалған login беті аккаунтты ұрлауы мүмкін." },
                { "id": "t52", "text": "Қолданбада камераға рұқсат сұрады (ойынға қатысы жоқ)", "verdict": "no_trust", "why": "Қатысы жоқ рұқсаттарды берме." },
                { "id": "t53", "text": "Параметрлерден рұқсаттарды шектеп қой", "verdict": "trust", "why": "Артық рұқсаттарды шектеу қауіпсіз." },
                { "id": "t54", "text": "Қауіпсіздік туралы хабарламаны оқып шық", "verdict": "trust", "why": "Ереже мен белгіні білу сені қорғайды." },
                { "id": "t55", "text": "Бейтаныс адам 'ата-анаңа айтпа' деді", "verdict": "no_trust", "why": "Ересектен жасыруды сұрау өте қауіпті белгі." }
              ]
            }
            """);
        gameRepository.save(game);
    }

    // ═══════════════════════════════════════════════════════════════
    //  GAME 1 — Фишинг-радар
    // ═══════════════════════════════════════════════════════════════
    private Game buildPhishingRadar() {
        Game game = new Game();
        game.setSlug("phishing-radar");
        game.setTitle("Фишинг-радар");
        game.setDescription("Қай хабарлама қауіпсіз, ал қайсысы алдауға тырысып тұрғанын тез анықта.");
        game.setInstructions("Әр хабарламаны оқы да, оны қауіпсіз немесе тұзақ деп белгіле. Соңында жүйе қай жерде қателеспеу керек болғанын көрсетеді.");
        game.setGameType("phishing-radar");
        game.setDifficulty("Орташа");
        game.setAccentColor("#ffb341");
        game.setRewardPoints(55);
        game.setEstimatedMinutes(6);
        game.setThumbnailLabel("RADAR");
        game.setFeatured(true);
        game.setContentJson("""
            {
              "type": "phishing-radar",
              "scenarios": [
                {
                  "id": 1,
                  "title": "Үш минуттағы сыйлық",
                  "message": "Сілтемеге өтіп, сирек скинді алу үшін құпиясөзіңді дәл қазір енгіз.",
                  "safe": false,
                  "explanation": "Құпиясөзді асықтырып сұрайтын сыйлықтар көбіне фишинг болады."
                },
                {
                  "id": 2,
                  "title": "Мұғалімнен хабарлама",
                  "message": "Ертеңгі экскурсия 10:00-ге ауысты. Нақты ақпарат мектеп чатында жарияланады.",
                  "safe": true,
                  "explanation": "Хабарлама сабырлы және құпия дерек сұрамайды."
                },
                {
                  "id": 3,
                  "title": "Банк атынан ескерту",
                  "message": "КАРТАҢ БҰҒАТТАЛАДЫ! Дереу сілтемеге өтіп, кодты енгіз.",
                  "safe": false,
                  "explanation": "Қорқыту мен асықтыру алаяқтардың жиі қолданатын тәсілі."
                },
                {
                  "id": 4,
                  "title": "Досыңнан хабарлама",
                  "message": "Сәлем, бұл мен. Жаңа нөмірге ауыстым. Анаңда менің контактым сақталды ма, тексерші.",
                  "safe": true,
                  "explanation": "Хабарлама тексеруді ұсынады, дерек немесе асығыстық сұрамайды."
                }
              ]
            }
            """);
        return game;
    }

    // ═══════════════════════════════════════════════════════════════
    //  GAME 2 — Чат қорғаны
    // ═══════════════════════════════════════════════════════════════
    private Game buildChatDefender() {
        Game game = new Game();
        game.setSlug("chat-defender");
        game.setTitle("Чат қорғаны");
        game.setDescription("Қиын чат жағдайында ең қауіпсіз әрекетті таңда және цифрлық шекараңды нығайт.");
        game.setInstructions("Әр жағдайға берілген жауаптардың бірін таңда. Ойын сенің реакцияңның неге қауіпсіз немесе қауіпті екенін түсіндіреді.");
        game.setGameType("chat-defender");
        game.setDifficulty("Орташа");
        game.setAccentColor("#7f5cff");
        game.setRewardPoints(60);
        game.setEstimatedMinutes(7);
        game.setThumbnailLabel("CHAT");
        game.setFeatured(true);
        game.setContentJson("""
            {
              "type": "chat-defender",
              "scenarios": [
                {
                  "id": 1,
                  "prompt": "Ойында жеңілгеннен кейін сені чатта мазақтай бастады.",
                  "choices": [
                    { "id": "a", "label": "Одан да дөрекі жауап беру", "correct": false, "feedback": "Бұл жанжалды тек күшейтеді." },
                    { "id": "b", "label": "Скриншот жасап, бұғаттап, чаттан шығу", "correct": true, "feedback": "Осылайша сен дәлелді сақтап, буллингті күшейтпейсің." },
                    { "id": "c", "label": "Аккаунтты бірден өшіріп тастау", "correct": false, "feedback": "Алдымен жағдайды тіркеп, көмек сұраған дұрыс." }
                  ]
                },
                {
                  "id": 2,
                  "prompt": "Бейтаныс адам жеке чатта сенен код пен телефон нөмірін сұрады.",
                  "choices": [
                    { "id": "a", "label": "Жауап бермей, бұғаттап, ересекке айту", "correct": true, "feedback": "Бұл жеке деректерді қорғаудың ең қауіпсіз жолы." },
                    { "id": "b", "label": "Тек кодты жіберу", "correct": false, "feedback": "Растау коды да жеке дерекке жатады." },
                    { "id": "c", "label": "Алдымен достарға тарату", "correct": false, "feedback": "Қауіпті хабарламаны таратудың қажеті жоқ." }
                  ]
                },
                {
                  "id": 3,
                  "prompt": "Бейтаныс адам ата-анаңнан жасыру үшін хат алмасуды сұрады.",
                  "choices": [
                    { "id": "a", "label": "Келісу, ренжітпеу үшін", "correct": false, "feedback": "Құпиялылық пен ересектерден оқшаулану — жиі қауіп белгісі." },
                    { "id": "b", "label": "Диалогты тоқтатып, ересекке айту", "correct": true, "feedback": "Қауіпсіз қарым-қатынас сенімді ересектерден жасырынуды талап етпейді." },
                    { "id": "c", "label": "Одан тағы фото мен дерек сұрау", "correct": false, "feedback": "Бұл жағдайды тек қиындатады." }
                  ]
                }
              ]
            }
            """);
        return game;
    }

    // ═══════════════════════════════════════════════════════════════
    //  Builder helpers
    // ═══════════════════════════════════════════════════════════════
    private Course course(
        String slug, String title, String subtitle, String description,
        String longDescription, String level, String category,
        String accentColor, String coverTag, int estimatedMinutes,
        boolean published, boolean featured, int sortOrder
    ) {
        Course course = new Course();
        course.setSlug(slug);
        course.setTitle(title);
        course.setSubtitle(subtitle);
        course.setDescription(description);
        course.setLongDescription(longDescription);
        course.setLevel(level);
        course.setCategory(category);
        course.setAccentColor(accentColor);
        course.setCoverTag(coverTag);
        course.setEstimatedMinutes(estimatedMinutes);
        course.setPublished(published);
        course.setFeatured(featured);
        course.setSortOrder(sortOrder);
        return course;
    }

    private Lesson lesson(
        String title, String summary, String content,
        String videoTitle, String videoUrl, String duration,
        String lessonType, String safetyChecklist, int position
    ) {
        Lesson lesson = new Lesson();
        lesson.setTitle(title);
        lesson.setSummary(summary);
        lesson.setContent(content);
        lesson.setVideoTitle(videoTitle);
        lesson.setVideoUrl(videoUrl);
        lesson.setDuration(duration);
        lesson.setLessonType(lessonType);
        lesson.setSafetyChecklist(safetyChecklist);
        lesson.setPosition(position);
        return lesson;
    }

    private Quiz quiz(String title, String description, int passingScore,
                      int position, List<QuizQuestion> questions) {
        Quiz quiz = new Quiz();
        quiz.setTitle(title);
        quiz.setDescription(description);
        quiz.setPassingScore(passingScore);
        quiz.setPosition(position);
        quiz.setQuestions(questions);
        return quiz;
    }

    private QuizQuestion question(String prompt, String explanation,
                                   int position, QuizOption... options) {
        QuizQuestion question = new QuizQuestion();
        question.setPrompt(prompt);
        question.setExplanation(explanation);
        question.setPosition(position);
        question.setOptions(List.of(options));
        return question;
    }

    private QuizOption option(String text, boolean correct) {
        QuizOption option = new QuizOption();
        option.setText(text);
        option.setCorrect(correct);
        return option;
    }
}
