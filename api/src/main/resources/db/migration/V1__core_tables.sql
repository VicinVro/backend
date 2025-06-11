CREATE TYPE gender_type AS ENUM ('Male', 'Female', 'Others');
CREATE TYPE preferred_language_type AS ENUM ('Hindi','English', 'Spanish', 'French', 'German', 'Chinese');
CREATE TYPE nationality_type AS ENUM (
    'Afghan', 'Albanian', 'Algerian', 'Andorran', 'Angolan', 'Antiguan', 'Argentine', 'Armenian', 'Australian', 'Austrian', 'Azerbaijani',
    'Bahamian', 'Bahraini', 'Bangladeshi', 'Barbadian', 'Belarusian', 'Belgian', 'Belizean', 'Beninese', 'Bhutanese', 'Bolivian', 'Bosnian', 'Botswanan', 'Brazilian', 'British', 'Bruneian', 'Bulgarian', 'Burkinabe', 'Burmese', 'Burundian',
    'CaboVerdean', 'Cambodian', 'Cameroonian', 'Canadian', 'CentralAfrican', 'Chadian', 'Chilean', 'Chinese', 'Colombian', 'Comorian', 'Congolese', 'CostaRican', 'Croatian', 'Cuban', 'Cypriot', 'Czech',
    'Danish', 'Djiboutian', 'Dominican', 'DominicanRepublican',
    'Ecuadorian', 'Egyptian', 'Salvadoran', 'EquatorialGuinean', 'Eritrean', 'Estonian', 'Eswatini', 'Ethiopian',
    'Fijian', 'Finnish', 'French',
    'Gabonese', 'Gambian', 'Georgian', 'German', 'Ghanaian', 'Greek', 'Grenadian', 'Guatemalan', 'Guinean', 'GuineaBissauan', 'Guyanese',
    'Haitian', 'Honduran', 'Hungarian',
    'Icelandic', 'Indian', 'Indonesian', 'Iranian', 'Iraqi', 'Irish', 'Israeli', 'Italian',
    'Jamaican', 'Japanese', 'Jordanian',
    'Kazakh', 'Kenyan', 'Kiribati', 'Korean', 'Kosovar', 'Kuwaiti', 'Kyrgyz',
    'Laotian', 'Latvian', 'Lebanese', 'Lesothan', 'Liberian', 'Libyan', 'Liechtensteiner', 'Lithuanian', 'Luxembourger',
    'Madagascan', 'Malawian', 'Malaysian', 'Maldivian', 'Malian', 'Maltese', 'Marshallese', 'Mauritanian', 'Mauritian', 'Mexican', 'Micronesian', 'Moldovan', 'Monacan', 'Mongolian', 'Montenegrin', 'Moroccan', 'Mozambican', 'Myanmarese',
    'Namibian', 'Nauruan', 'Nepalese', 'Dutch', 'NewZealander', 'Nicaraguan', 'Nigerian', 'Nigerien', 'NorthMacedonian', 'Norwegian',
    'Omani',
    'Pakistani', 'Palauan', 'Palestinian', 'Panamanian', 'PapuaNewGuinean', 'Paraguayan', 'Peruvian', 'Filipino', 'Polish', 'Portuguese',
    'Qatari',
    'Romanian', 'Russian', 'Rwandan',
    'SaintKittsAndNevisian', 'SaintLucian', 'SaintVincentian', 'Samoan', 'SanMarinese', 'SaoTomean', 'SaudiArabian', 'Senegalese', 'Serbian', 'Seychellois', 'SierraLeonean', 'Singaporean', 'Slovak', 'Slovenian', 'SolomonIslander', 'Somali', 'SouthAfrican', 'SouthSudanese', 'Spanish', 'SriLankan', 'Sudanese', 'Surinamese', 'Swedish', 'Swiss', 'Syrian',
    'Taiwanese', 'Tajik', 'Tanzanian', 'Thai', 'Timorese', 'Togolese', 'Tongan', 'Trinidadian', 'Tunisian', 'Turkish', 'Turkmen', 'Tuvaluan',
    'Ugandan', 'Ukrainian', 'Emirati', 'BritishAmerican', 'Uruguayan', 'Uzbek',
    'Vanuatuan', 'Venezuelan', 'Vietnamese',
    'Yemeni',
    'Zambian', 'Zimbabwean'
);
CREATE TYPE profession_type AS ENUM (
    'SoftwareDeveloper', 'Designer', 'BusinessAnalyst', 'QAEngineer', 'DataScientist', 'MachineLearningEngineer',
    'DevOpsEngineer', 'CloudArchitect', 'NetworkAdministrator', 'DatabaseAdministrator', 'SecurityAnalyst',
    'AIResearcher', 'BlockchainDeveloper', 'GameDeveloper', 'EmbeddedSystemsEngineer', 'FrontendDeveloper',
    'BackendDeveloper', 'FullStackDeveloper', 'MobileAppDeveloper', 'UIUXDesigner', 'TechnicalWriter',
    'ITSupportSpecialist', 'SystemsAdministrator', 'CyberSecuritySpecialist', 'SiteReliabilityEngineer',
    'CloudEngineer', 'ITProjectManager', 'ProductManager', 'SolutionsArchitect',

    -- Engineering
    'ElectricalEngineer', 'MechanicalEngineer', 'CivilEngineer', 'AerospaceEngineer', 'BiomedicalEngineer',
    'ChemicalEngineer', 'EnvironmentalEngineer', 'RoboticsEngineer', 'IndustrialEngineer', 'StructuralEngineer',
    'MarineEngineer', 'PetroleumEngineer', 'AutomotiveEngineer', 'AIProductManager',

    -- Science & Research
    'ResearchScientist', 'Statistician', 'Economist', 'Biotechnologist', 'Physicist', 'Mathematician', 'Chemist',
    'Geologist', 'Astronomer', 'Meteorologist', 'Geneticist', 'Zoologist', 'Ecologist', 'Neuroscientist', 'Pharmacologist',

    -- Finance & Business
    'FinancialAnalyst', 'Accountant', 'Actuary', 'InvestmentBanker', 'RiskManager', 'TaxConsultant', 'Auditor',
    'BusinessConsultant', 'Entrepreneur', 'SupplyChainManager', 'LogisticsManager', 'OperationsManager',
    'ECommerceManager', 'ManagementConsultant', 'VentureCapitalist',

    -- Marketing & Sales
    'MarketingManager', 'SalesManager', 'AdvertisingManager', 'SEOExpert', 'ContentStrategist', 'PublicRelationsManager',
    'SocialMediaManager', 'BrandManager', 'GrowthHacker', 'MarketResearcher', 'EventPlanner', 'CustomerSuccessManager',

    -- Legal & Government
    'HRManager', 'Recruiter', 'LegalAdvisor', 'CorporateLawyer', 'Judge', 'Attorney', 'Paralegal', 'ComplianceOfficer',
    'Diplomat', 'Politician', 'CivilServant', 'IntelligenceAnalyst', 'PolicyAnalyst',

    -- Education
    'Teacher', 'Professor', 'SchoolPrincipal', 'Lecturer', 'Historian', 'AcademicCounselor', 'EducationConsultant',
    'SpecialEducationTeacher', 'Librarian', 'LanguageInstructor',

    -- Arts, Media & Design
    'Journalist', 'Copywriter', 'FilmDirector', 'Photographer', 'MotionGraphicsDesigner', 'Animator', 'VideoEditor',
    'SoundEngineer', 'MusicProducer', 'VoiceActor', 'ArtCurator', 'TattooArtist', 'InteriorDesigner', 'FashionDesigner',
    'Illustrator',

    -- Healthcare & Wellness
    'Doctor', 'Surgeon', 'Pharmacist', 'Veterinarian', 'Dentist', 'Psychiatrist', 'Psychologist', 'Therapist',
    'Nutritionist', 'PersonalTrainer', 'PhysicalTherapist', 'Chiropractor', 'SpeechTherapist', 'OccupationalTherapist',
    'Radiologist', 'Optometrist', 'Cardiologist', 'Pediatrician', 'NursePractitioner', 'Dermatologist',

    -- Hospitality, Travel & Services
    'Chef', 'HotelManager', 'FlightAttendant', 'Pilot', 'TravelAgent', 'TourGuide', 'Bartender', 'RestaurantManager',
    'CruiseDirector', 'EventCoordinator',

    -- Public Safety & Emergency Services
    'Firefighter', 'PoliceOfficer', 'MilitaryOfficer', 'Paramedic', 'Detective', 'CorrectionsOfficer', 'SecurityGuard',

    -- Sports & Athletics
    'ProfessionalAthlete', 'Coach', 'Referee', 'SportsAnalyst', 'SportsJournalist',

    -- Skilled Trades
    'Electrician', 'Plumber', 'Carpenter', 'Mechanic', 'Welder', 'Blacksmith', 'Mason', 'HVACTechnician', 'Locksmith', 'Roofer',

    -- Agriculture & Environmental Sciences
    'Farmer', 'AgriculturalScientist', 'Conservationist', 'WildlifeBiologist', 'FisheryScientist', 'ParkRanger',

    -- Others
    'Astronaut', 'Magician', 'StuntPerformer', 'YouTuber', 'Podcaster', 'SocialWorker', 'EthicalHacker', 'CryptoTrader',
    'DroneOperator', 'Archaeologist'
);
CREATE TYPE skills_type AS ENUM (
    -- Programming & IT Skills
    'Java', 'Python', 'JavaScript', 'CSharp', 'CPlusPlus', 'PHP', 'Swift', 'Kotlin', 'Ruby', 'GoLang', 'Rust',
    'TypeScript', 'Dart', 'R', 'Scala', 'Perl', 'Haskell', 'MATLAB', 'ShellScripting', 'SQL', 'NoSQL',
    'HTML', 'CSS', 'ReactJS', 'Angular', 'VueJS', 'NodeJS', 'ExpressJS', 'Django', 'Flask', 'SpringBoot',
    'ASPNet', 'Laravel', 'GraphQL', 'RESTfulAPIs', 'Microservices', 'Docker', 'Kubernetes', 'Terraform',
    'Jenkins', 'CI_CD', 'Git', 'GitHub', 'GitLab', 'Bitbucket', 'CloudComputing', 'AWS', 'Azure', 'GCP',
    'Firebase', 'LinuxAdministration', 'WindowsServer', 'CyberSecurity', 'EthicalHacking',
    'PenetrationTesting', 'NetworkSecurity', 'Blockchain', 'SmartContracts', 'Ethereum', 'Solidity',
    'AI', 'MachineLearning', 'DeepLearning', 'NLP', 'ComputerVision', 'DataScience', 'DataEngineering',
    'BigData', 'Hadoop', 'Spark', 'Kafka', 'DataVisualization', 'Tableau', 'PowerBI', 'BusinessIntelligence',
    'QuantumComputing', 'DevOps', 'SiteReliabilityEngineering', 'ITSupport', 'TechnicalWriting',

    -- Engineering Skills
    'ElectricalCircuitDesign', 'EmbeddedSystems', 'Robotics', 'Mechatronics', 'CAD', 'SolidWorks',
    'AutoCAD', 'MATLABSimulations', 'ControlSystems', 'SignalProcessing', 'MechanicalDesign',
    'Thermodynamics', 'StructuralEngineering', 'FluidMechanics', 'ManufacturingProcesses',
    'IndustrialAutomation', 'CivilEngineering', 'ConstructionManagement', 'EnvironmentalEngineering',

    -- Business & Finance Skills
    'FinancialModeling', 'Accounting', 'RiskManagement', 'Auditing', 'InvestmentAnalysis',
    'CorporateFinance', 'TaxPlanning', 'CryptocurrencyTrading', 'ForexTrading', 'SupplyChainManagement',
    'LogisticsManagement', 'OperationsManagement', 'Procurement', 'SalesStrategy', 'MarketingStrategy',
    'BrandManagement', 'SEO', 'ContentMarketing', 'SocialMediaMarketing', 'PPCAdvertising', 'GoogleAds',
    'FacebookMarketing', 'EmailMarketing', 'AffiliateMarketing', 'CRM', 'CustomerSuccess',

    -- Soft Skills & Management
    'Leadership', 'Communication', 'PublicSpeaking', 'Negotiation', 'CriticalThinking', 'ProblemSolving',
    'TimeManagement', 'ProjectManagement', 'AgileMethodologies', 'Scrum', 'Kanban', 'LeanStartup',
    'DesignThinking', 'Coaching', 'EmotionalIntelligence', 'DecisionMaking', 'TeamBuilding',
    'Adaptability', 'ConflictResolution', 'Persuasion', 'Creativity', 'Resilience',

    -- Healthcare & Medical Skills
    'FirstAid', 'CPR', 'EmergencyMedicine', 'PatientCare', 'MedicalDiagnosis', 'MedicalResearch',
    'Pharmacology', 'ClinicalTrials', 'NursingCare', 'Physiotherapy', 'OccupationalTherapy',
    'SpeechTherapy', 'NutritionScience', 'MentalHealthCounseling', 'Psychiatry', 'Surgery',
    'Anesthesiology', 'Dermatology', 'Radiology', 'MedicalImaging', 'Pathology', 'VeterinaryCare',

    -- Arts & Media Skills
    'GraphicDesign', 'UIUXDesign', 'AdobePhotoshop', 'AdobeIllustrator', 'AdobeXD', 'Figma',
    'Sketch', 'Animation', 'VideoEditing', 'FilmMaking', 'SoundEngineering', 'MusicProduction',
    'Photography', 'PhotoEditing', 'DigitalPainting', 'FashionDesign', 'InteriorDesign',
    'Modeling', 'GameDesign', 'VirtualReality', 'AugmentedReality', 'Storyboarding',
    'Copywriting', 'Screenwriting', 'Blogging', 'Podcasting', 'VoiceActing', 'PublicRelations',

    -- Legal & Government Skills
    'LegalResearch', 'ContractLaw', 'CorporateLaw', 'CriminalLaw', 'IntellectualPropertyLaw',
    'HumanRightsLaw', 'EnvironmentalLaw', 'GovernmentPolicyAnalysis', 'PublicAdministration',
    'Diplomacy', 'InternationalRelations', 'PoliticalStrategy', 'SocialWork', 'CommunityDevelopment',

    -- Science & Research Skills
    'DataAnalysis', 'ResearchMethodologies', 'ScientificWriting', 'Bioinformatics',
    'Genetics', 'MolecularBiology', 'ChemistryLabSkills', 'PhysicsSimulations', 'Astronomy',
    'Geology', 'EnvironmentalScience', 'Nanotechnology', 'Neuroscience', 'Biostatistics',
    'Archaeology', 'Paleontology', 'Oceanography', 'RenewableEnergy',

    -- Sports & Physical Fitness
    'PersonalTraining', 'StrengthTraining', 'YogaInstruction', 'SportsCoaching',
    'AthleticConditioning', 'EnduranceTraining', 'Swimming', 'MartialArts', 'Pilates',
    'Cycling', 'TennisCoaching', 'BasketballCoaching', 'SoccerTraining', 'GolfInstruction',

    -- Miscellaneous Skills
    'Cooking', 'Baking', 'Gardening', 'HomeImprovement', 'Woodworking', 'Carpentry', 'Plumbing',
    'ElectricalWork', 'AutomotiveRepair', 'DroneOperation', 'EventPlanning', 'WeddingPlanning',
    'RealEstateInvestment', 'InteriorDecorating', 'HandLettering', 'Calligraphy', 'ChessStrategy',
    'StockMarketTrading', 'CryptocurrencyMining', 'Meditation', 'Mindfulness', 'Languages',
    'SignLanguage', 'Translation', 'Interpretation', 'Astrology', 'TarotReading', 'SurvivalSkills'
);
CREATE TYPE hobbies_type AS ENUM (
    'Painting', 'Drawing', 'Sketching', 'Calligraphy', 'WatercolorPainting', 'OilPainting', 'AcrylicPainting',
    'DigitalArt', 'GraffitiArt', 'Sculpting', 'Pottery', 'Ceramics', 'WoodCarving', 'JewelryMaking', 'Origami',
    'Scrapbooking', 'Embroidery', 'Knitting', 'Crochet', 'Sewing', 'FashionDesign', 'InteriorDesign', 'HandLettering',
    'GlassBlowing', 'PaperCrafting', 'Weaving', 'Quilting', 'LeatherCrafting',

    -- Writing & Literature
    'CreativeWriting', 'PoetryWriting', 'Storytelling', 'Blogging', 'Copywriting', 'Journaling',
    'Screenwriting', 'Playwriting', 'WritingFanFiction', 'FreelanceWriting', 'NovelWriting', 'FlashFiction',
    'TechnicalWriting', 'Ghostwriting', 'ReviewingBooks', 'Editing', 'Proofreading',

    -- Sports & Athletics
    'Running', 'Jogging', 'MarathonRunning', 'TrailRunning', 'Sprinting', 'Triathlon', 'Yoga', 'Pilates',
    'StrengthTraining', 'Weightlifting', 'Bodybuilding', 'CrossFit', 'Gymnastics', 'RockClimbing',
    'Bouldering', 'Skateboarding', 'Parkour', 'Surfing', 'Windsurfing', 'KiteSurfing', 'Snowboarding',
    'Skiing', 'IceSkating', 'RollerSkating', 'Cycling', 'MountainBiking', 'BMXRiding', 'Swimming',
    'Snorkeling', 'ScubaDiving', 'Freediving', 'Rowing', 'Canoeing', 'Kayaking', 'Paddleboarding',
    'WhitewaterRafting', 'Fishing', 'Archery', 'Hunting', 'Paintball', 'Airsoft', 'Fencing',
    'Judo', 'Karate', 'Taekwondo', 'JiuJitsu', 'MuayThai', 'Boxing', 'Kickboxing', 'Wrestling',
    'Basketball', 'Soccer', 'Football', 'Tennis', 'TableTennis', 'Badminton', 'Cricket', 'Baseball',
    'Softball', 'Volleyball', 'Golf', 'Bowling', 'Darts', 'Billiards', 'Chess', 'Checkers',
    'Poker', 'Bridge', 'Sudoku', 'CrosswordPuzzles', 'JigsawPuzzles', 'RubiksCube',

    -- Technology & Gaming
    'Coding', 'AppDevelopment', 'WebDevelopment', 'EthicalHacking', 'AIProgramming', 'GameDevelopment',
    'Robotics', 'Modeling', 'VideoEditing', 'Vlogging', 'Streaming', 'Podcasting', 'DroneFlying',
    'VirtualRealityGaming', 'AugmentedRealityExperiences', 'CyberSecurity', 'CryptocurrencyTrading',
    'StockMarketAnalysis', 'DataScience', 'MachineLearning', 'Electronics', 'HamRadio',

    -- Outdoor Activities
    'Hiking', 'Backpacking', 'Camping', 'Stargazing', 'BirdWatching', 'WildlifePhotography', 'Gardening',
    'Farming', 'Beekeeping', 'MushroomForaging', 'SurvivalSkills', 'Bushcraft', 'TreasureHunting',
    'Geocaching', 'MetalDetecting', 'Astronomy', 'Meteorology', 'FossilHunting', 'RockCollecting',

    -- Music & Performing Arts
    'Singing', 'PlayingGuitar', 'PlayingPiano', 'PlayingViolin', 'PlayingDrums', 'PlayingFlute',
    'PlayingSaxophone', 'PlayingTrumpet', 'PlayingHarmonica', 'Beatboxing', 'MusicProduction',
    'DJing', 'ComposingMusic', 'Songwriting', 'Dancing', 'Breakdancing', 'BallroomDancing',
    'SalsaDancing', 'Tango', 'Ballet', 'HipHopDance', 'JazzDance', 'TapDancing', 'StandUpComedy',
    'Acting', 'Theater', 'MagicTricks', 'Ventriloquism', 'MimeActing',

    -- Collecting & Memorabilia
    'StampCollecting', 'CoinCollecting', 'AntiqueCollecting', 'ComicBookCollecting', 'VinylRecordCollecting',
    'CardCollecting', 'ToyCollecting', 'DollCollecting', 'ModelTrainBuilding', 'MiniatureBuilding',
    'CollectingAutographs', 'CollectingSportsMemorabilia', 'FossilCollecting',
    'WineCollecting', 'BottleCapCollecting',

    -- Social & Community Activities
    'Volunteering', 'Fundraising', 'Teaching', 'Mentoring', 'PublicSpeaking', 'Debate', 'Toastmasters',
    'HostingEvents', 'OrganizingMeetups', 'CommunityService', 'PetRescue', 'AnimalSheltering',
    'SocialNetworking', 'Coaching',

    -- Food & Drink Hobbies
    'Cooking', 'Baking', 'Barbecuing', 'HomeBrewing', 'WineTasting', 'Mixology', 'CoffeeBrewing',
    'ChocolateMaking', 'IceCreamMaking', 'FoodCritiquing', 'UrbanFarming',

    -- Travel & Exploration
    'RoadTrips', 'TravelBlogging', 'CulturalExploration', 'HistoricalTouring',
    'TrainJourneys', 'AirTravel', 'CruiseTrips', 'ScubaDivingExpeditions', 'AdventureTravel',

    -- DIY & Handicrafts
    'FurnitureMaking', 'HomeImprovement', 'DIYProjects', 'CandleMaking', 'SoapMaking', 'PerfumeMaking',
    'Upcycling', 'CarRestoration', 'MotorcycleBuilding', 'BicycleRepair',

    -- Pet & Animal Hobbies
    'DogTraining', 'CatTraining', 'AquariumKeeping', 'FishBreeding', 'ReptileKeeping', 'BirdTraining',
    'HorseRiding', 'Falconry',

    -- Relaxation & Mindfulness
    'Meditation', 'Mindfulness', 'ASMRListening', 'CollectingCrystals', 'Aromatherapy',
    'SoundHealing', 'HotSpringSoaking', 'SaunaTherapy', 'DeepBreathingExercises',

    -- Competitive & Board Games
    'BoardGaming', 'CardGames', 'StrategyGames', 'OnlineGaming', 'eSports', 'TriviaNights',
    'CompetitiveScrabble', 'RolePlayingGames', 'DungeonsAndDragons', 'Warhammer40k',

    -- Miscellaneous & Unusual Hobbies
    'UrbanExploration', 'GhostHunting', 'Cosplaying', 'EscapeRoomChallenges', 'LARPing', 'FantasyWriting',
    'SpeedReading', 'SignLanguage', 'LanguageLearning', 'ConLangCreation', 'PaperCraft',
    'CollectingMaps', 'DIYGadgets', 'Inventing', 'ReviewingMovies',

    -- Automotive & Motorsports
    'CarRacing', 'DragRacing', 'MotorcycleRacing', 'OffRoadRacing', 'DroneRacing', 'QuadBiking',
    'CarDetailing', 'ClassicCarRestoration', 'ElectricVehicleCustomization'
);
CREATE TYPE interests_type AS ENUM (
    'AI', 'MachineLearning', 'CyberSecurity', 'Blockchain', 'CloudComputing', 'QuantumComputing', 'OpenSource',
    'Astronomy', 'SpaceExploration', 'Genetics', 'Neuroscience', 'EnvironmentalScience', 'Physics', 'Chemistry', 'Biology',
    'Music', 'Film', 'Photography', 'GraphicDesign', 'Animation', 'Painting', 'Acting', 'Writing', 'Fashion',
    'Soccer', 'Basketball', 'Tennis', 'Swimming', 'Gym', 'Yoga', 'Running', 'Cycling', 'MartialArts', 'Hiking', 'Climbing',
    'Reading', 'Poetry', 'History', 'Philosophy', 'Psychology', 'Mythology', 'Linguistics', 'Chess', 'Puzzles',
    'Volunteering', 'Activism', 'CulturalEvents', 'Traveling', 'Cooking', 'Gardening', 'Meditation', 'Mindfulness',
    'VideoGames', 'BoardGames', 'eSports', 'VRGaming', 'DungeonsAndDragons', 'Poker',
    'StockMarket', 'Cryptocurrency', 'RealEstate', 'Entrepreneurship', 'Marketing', 'Sales', 'Leadership',
    'Cars', 'Motorcycles', 'Aviation', 'Collecting', 'DIYProjects', 'AstronomyPhotography', 'SurvivalSkills'
);
CREATE TYPE availability_type AS ENUM ('Active', 'Offline');
CREATE TYPE gen_type AS ENUM ('GenX', 'Millennial', 'GenZ');
CREATE TYPE education_type AS ENUM ('HighSchool', 'Bachelors', 'Masters', 'PhD');
CREATE TYPE auth_provider_type AS ENUM ('Manual','Google','Facebook');

-- ==============================
-- TABLE: user_auth (User Authentication)
-- ==============================
CREATE TABLE IF NOT EXISTS user_auth (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255),
    reset_password_otp VARCHAR(10),
    phone_otp VARCHAR(10),
    is_phone_no_verified BOOLEAN NOT NULL DEFAULT FALSE,
    phone_otp_expiry TIMESTAMP WITH TIME ZONE,
    reset_password_otp_expiry TIMESTAMP WITH TIME ZONE,
    email_confirmed_at TIMESTAMP WITH TIME ZONE,
    deleted_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    google_auth_login BOOLEAN,
    google_access_token_oauth TEXT,
    google_user_id VARCHAR(255),
    create_profile_auth_provider auth_provider_type NOT NULL,
    last_auth_provider auth_provider_type
);

-- ==============================
-- TABLE: user_auth_providers (Stores multiple authentication providers per user)
-- ==============================
CREATE TABLE IF NOT EXISTS user_auth_providers (
    user_id UUID NOT NULL,
    provider auth_provider_type NOT NULL,
    PRIMARY KEY (user_id, provider),
    FOREIGN KEY (user_id) REFERENCES user_auth(id) ON DELETE CASCADE
);

-- ==============================
-- TABLE: user_profile (User Profile Information)
-- ==============================
CREATE TABLE IF NOT EXISTS user_profile (
    id UUID PRIMARY KEY,
    full_name VARCHAR(255),
    profile_url VARCHAR(255),
    gender gender_type,
    username VARCHAR(50) NOT NULL UNIQUE,
    phone_number VARCHAR(20),
    is_email_verified BOOLEAN NOT NULL DEFAULT FALSE CHECK (is_email_verified IN (TRUE, FALSE)),
    date_of_birth DATE CHECK (date_of_birth <= CURRENT_DATE), -- Ensures valid DOB
    user_profession profession_type,
    user_skills skills_type[], -- Stores multiple skills as an array
    user_hobbies hobbies_type[], -- Stores multiple hobbies as an array
    user_interests interests_type[], -- Stores multiple interests as an array
    user_availability availability_type,
    user_gen gen_type,
    user_education JSONB, -- Stores educational qualifications as JSON key-value pairs
    preferred_lang preferred_language_type,
    is_user_adult BOOLEAN NOT NULL DEFAULT FALSE CHECK (is_user_adult IN (TRUE, FALSE)),
    nationality nationality_type,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL
);

-- Enable PostGIS Extension (Run only if not already enabled)
CREATE EXTENSION IF NOT EXISTS postgis;

-- Create Table for User Locations
CREATE TABLE user_location (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL UNIQUE,
    location GEOGRAPHY(Point, 4326) NOT NULL,
    last_updated TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create Index for Faster Geospatial Queries
CREATE INDEX idx_user_location ON user_location USING GIST(location);


