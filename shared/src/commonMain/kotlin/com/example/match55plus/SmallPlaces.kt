package com.example.match55plus

// Mindre orter i varje län: namn, latitud och longitud. De större finns i Places.kt.
// Källa: SCB, Statistiska tätorter 2025, alla orter med minst 200 invånare. Läget är ortens mitt.
// Där SCB har slagit ihop orter har varje ort en egen rad med samma läge.
internal val smallPlacesByCounty = mapOf(
    "Blekinge" to "Backaryd 56.35 15.15, Bräkne-Hoby 56.23 15.12, Brömsebro 56.30 16.00, Bökenäs 56.15 15.36, " +
            "Drottningskär 56.11 15.55, Eringsboda 56.44 15.37, Fridlevstad 56.27 15.54, Fågelmara 56.26 15.95, " +
            "Färmanstorp 56.17 15.50, Gränum 56.23 14.61, Gängletorp 56.17 15.74, Hallabro 56.39 15.10, " +
            "Hasslö 56.11 15.47, Holmsjö 56.42 15.54, Horsaryd 56.17 14.83, Hällaryd 56.20 14.95, " +
            "Hällevik 56.01 14.70, Hörvik 56.04 14.76, Johannishus 56.22 15.41, Jämjö 56.19 15.84, " +
            "Jämshög 56.24 14.53, Kallinge 56.25 15.29, Korsanäs 56.15 15.36, Kuggeboda 56.15 15.36, " +
            "Kyrkhult 56.36 14.59, Kättilsmåla 56.27 15.74, Listerby 56.19 15.39, Ljungaviken 56.05 14.61, " +
            "Lörby 56.07 14.70, Matvik 56.17 14.95, Mjällby 56.05 14.68, Möcklö 56.15 15.76, Mörrum 56.20 14.75, " +
            "Norje 56.12 14.68, Nättraby 56.20 15.53, Nävragöl 56.37 15.57, Pukavik 56.16 14.68, " +
            "Ramdala 56.18 15.77, Ronnebyhamn 56.18 15.29, Rödeby 56.26 15.62, Sandviken 56.02 14.60, " +
            "Saxemara 56.16 15.22, Senoren 56.13 15.74, Siretorp 56.02 14.60, Sjuhalla 56.19 15.56, " +
            "Skavkulla 56.18 15.51, Skavkulla brygga 56.17 15.50, Skillingenäs 56.18 15.51, " +
            "Spjutsbygd 56.31 15.59, Spjälkö 56.16 15.22, Stensnäset 56.16 15.73, Stilleryd 56.17 14.83, " +
            "Sturkö 56.11 15.68, Svängsta 56.26 14.77, Torhamn 56.10 15.85, Trummenäs 56.16 15.73, " +
            "Tving 56.31 15.47, Vettekulla 56.17 14.95, Vilshult 56.35 14.48, Västra Näs 56.02 14.60, " +
            "Ysane 56.09 14.65, Åryd 56.21 15.01",
    "Dalarna" to "Alvik 60.75 14.86, Aspeboda 60.56 15.50, Backa 60.92 15.10, Bengtsheden 60.71 15.87, " +
            "Bispberg 60.36 15.79, Bjursås 60.74 15.45, Björbo 60.46 14.72, Blixbo 60.64 15.84, " +
            "Blötberget 60.13 15.06, Boda 61.01 15.22, Bomsarvet 60.56 15.09, Bonäs 61.07 14.49, " +
            "Brunnsberg 61.29 13.92, Bäsna 60.54 15.21, Dala-Floda 60.50 14.80, Danholn 60.62 15.80, " +
            "Djura 60.61 15.01, Enbacka 60.41 15.60, Enviken 60.80 15.81, Evertsberg 61.14 13.96, " +
            "Folkärna 60.16 16.31, Fors 60.21 16.31, Fredriksberg västra 60.14 14.37, " +
            "Fredriksberg östra 60.14 14.39, Furudal 61.17 15.13, Gagnef 60.60 15.07, Gamla Berget 60.60 15.57, " +
            "Garpenberg 60.31 16.19, Gesunda 60.89 14.55, Gonäs 60.15 15.10, Grycksbo 60.69 15.48, " +
            "Grängesberg 60.08 15.02, Grängesberg västra 60.08 14.98, Gulleråsen 61.06 15.19, Hagge 60.12 15.27, " +
            "Halvarsgårdarna 60.41 15.38, Heden 60.46 14.47, Hjortnäs 60.78 14.97, Horndal 60.29 16.41, " +
            "Husby 60.39 16.00, Håksberg 60.18 15.20, Häradsbygden 60.70 15.05, Hökviken 60.65 15.63, " +
            "Idre 61.86 12.72, Insjön 60.68 15.09, Järna 60.54 14.38, Karlsbyheden 60.64 15.84, " +
            "Korsgården 60.60 15.57, Laggarudden 60.17 15.16, Lima 60.94 13.36, Limedsforsen 60.88 13.40, " +
            "Linghed 60.80 15.81, Långshyttan 60.45 16.04, Malungsfors 60.73 13.55, Mockfjärd 60.50 14.96, " +
            "Naglarby 60.41 15.60, Nedre Gärdsjö 60.93 15.23, Nittsjö 60.92 15.10, Nordanö 60.15 16.24, " +
            "Norr Amsberg 60.53 15.35, Norrbo 60.26 14.95, Nusnäs 60.96 14.64, Nyhammar 60.28 14.97, " +
            "Näs bruk 60.18 16.47, Ornäs 60.50 15.53, Persbo 60.21 15.22, Repbäcken 60.52 15.34, " +
            "Rot 61.25 14.05, Röjeråsen 60.94 14.98, Saxdalen 60.15 14.98, Selja 61.02 14.47, " +
            "Sifferbo 60.56 15.23, Siljansnäs 60.77 14.88, Skansbacken 60.46 14.47, Skattungbyn 61.18 14.85, " +
            "Skedvi kyrkby 60.41 15.81, Skålö 60.55 14.30, Sollerön 60.92 14.62, Solvarbo 60.39 15.67, " +
            "Stenis 60.94 14.47, Sundborn 60.65 15.77, Sunnansjö 60.22 14.97, Sunnanäng 60.78 14.97, " +
            "Svärdsjö 60.74 15.90, Sågmyra 60.71 15.30, Sälen 61.16 13.27, Särna 61.69 13.13, Sätra 60.92 15.10, " +
            "Söderbärke 60.07 15.57, Sörvik 60.19 15.14, Toftbyn 60.71 15.78, Torsång 60.47 15.56, " +
            "Transtrand 61.08 13.32, Tällberg 60.82 15.00, Uggelviken 60.65 15.63, Vad 60.03 15.66, " +
            "Venjan 60.96 13.90, Vika 60.51 15.72, Vikarbyn 60.91 15.02, Vikmanshyttan 60.30 15.83, " +
            "Vinäs 60.97 14.54, Våmhus 61.11 14.47, Västansjö 60.26 14.95, Västanvik 60.73 14.95, " +
            "Västerby 60.31 15.93, Västermyckeläng 61.21 14.03, Västtjärna 60.56 15.09, Yttertänger 60.80 15.81, " +
            "Åsen 61.28 13.82, Äppelbo 60.48 14.04, Österå 60.65 15.63, Östtjärna 60.56 15.09, " +
            "Övertänger 60.86 15.75",
    "Gotland" to "Brissund 57.71 18.38, Burgsvik 57.03 18.28, Fårösund 57.86 19.05, Havdhem 57.16 18.33, " +
            "Klintehamn 57.39 18.21, Ljugarn 57.34 18.71, Lärbro 57.79 18.79, Romakloster 57.51 18.46, " +
            "Själsö 57.71 18.38, Stånga 57.28 18.48, Tingstäde 57.73 18.61, Tofta 57.49 18.14, " +
            "Vibble 57.60 18.22, Väskinde 57.69 18.42, Västergarn 57.44 18.15, Västerhejde 57.59 18.23",
    "Gävleborg" to "Alfta 61.35 16.06, Arbrå 61.47 16.37, Backberg 60.62 16.62, Berg 60.41 17.03, Bergby 60.92 17.06, " +
            "Bergvik 61.25 16.83, Björke 60.77 17.19, Delsbo 61.80 16.56, Edsta 61.77 17.00, " +
            "Enånger 61.55 17.01, Forsbacka 60.61 16.90, Forsby 60.71 17.14, Freluga 61.33 16.29, " +
            "Friggesund 61.90 16.55, Furuvik 60.65 17.33, Färila 61.80 15.86, Gnarp 62.05 17.24, " +
            "Hagen 61.82 16.58, Hammarby 60.54 16.57, Harkskär 60.76 17.34, Harmånger 61.93 17.22, " +
            "Hassela 62.11 16.70, Hedesunda 60.40 17.00, Hillsta 60.60 16.65, Iggesund 61.65 17.08, " +
            "Ilsbo 61.86 17.05, Jäderfors 60.66 16.70, Järbo 60.72 16.59, Järvsö 61.71 16.16, " +
            "Jättendal 61.98 17.26, Kilafors 61.23 16.56, Klapparvik 61.29 17.15, Knåda 61.39 15.89, " +
            "Kungsgården 60.61 16.61, Källvik 61.29 17.15, Lillhaga 61.83 16.05, Lingbo 61.05 16.69, " +
            "Ljusne 61.21 17.13, Los 61.74 15.17, Lottefors 61.41 16.41, Malenedal 61.29 17.15, " +
            "Marmaskogen 61.28 16.93, Marmaverken 61.27 16.88, Mohed 61.29 16.83, Njutånger 61.61 17.05, " +
            "Norrberg 60.62 16.62, Norrsundet 60.93 17.14, Näsbyn 61.82 16.58, Näsviken 61.76 16.87, " +
            "Rengsjö 61.36 16.61, Robertsholm 60.57 16.27, Roteberg 61.40 15.83, Runemo 61.36 16.14, " +
            "Sandarne 61.26 17.15, Se 60.60 16.65, Segersta 61.27 16.65, Sibo 61.22 16.61, Stocka 61.89 17.34, " +
            "Storvik 60.59 16.53, Strömsbruk 61.87 17.32, Sälgsjön 60.62 17.11, Sörforsa 61.72 16.97, " +
            "Tallåsen 61.86 16.01, Tomta 61.82 16.58, Torsåker 60.51 16.47, Trödje 60.82 17.22, " +
            "Trönö 61.39 16.83, Utvalnäs 60.76 17.34, Vallsta 61.52 16.36, Vallvik 61.18 17.18, " +
            "Vannsätter 61.26 16.79, Viksjöfors 61.34 15.96, Västerberg 60.60 16.55, Åbyggeby 60.74 17.11, " +
            "Åmot 60.96 16.45, Årsunda 60.52 16.73, Åshammar 60.64 16.55, Österfärnebo 60.31 16.80, " +
            "Överhärde 60.62 16.97",
    "Halland" to "Bergagård 56.99 12.58, Bläshammar 57.15 12.24, Bua 57.23 12.12, Buerås 57.42 11.97, " +
            "Dala 57.41 12.22, Dotetorp 57.39 12.15, Eldsberga 56.60 12.99, Fegen 57.11 13.04, " +
            "Fjärås kyrkby 57.46 12.17, Fjärås station 57.43 12.16, Frillesås 57.31 12.18, " +
            "Frösakull 56.67 12.73, Genevad 56.57 13.03, Getinge 56.82 12.73, Getterön 57.12 12.21, " +
            "Glommen 56.94 12.37, Gullbrandstorp 56.70 12.73, Gullbranna 56.59 12.95, Halla Heberg 57.45 11.94, " +
            "Harplinge 56.74 12.73, Hasslöv 56.41 13.01, Haverdal 56.73 12.67, Heberg 56.88 12.63, " +
            "Himle 57.07 12.37, Hishult 56.43 13.31, Hjälm 57.49 12.17, Holm 56.74 12.85, Hunnestad 57.10 12.36, " +
            "Kinnared 57.03 13.10, Klev 57.39 12.15, Kläppa 57.36 12.16, Knäred 56.52 13.33, " +
            "Kungsäter 57.31 12.57, Kvibille 56.78 12.83, Källstorp 57.27 12.19, Köinge 57.06 12.64, " +
            "Landeryd 57.08 13.27, Laxvik 56.60 12.92, Lilla Tjärby 56.53 13.06, Lingome 57.26 12.12, " +
            "Långasand 56.83 12.61, Långås 56.98 12.45, Mellbystrand 56.48 12.94, Moarna 57.05 12.35, " +
            "Morup 56.98 12.40, Nordvära 57.27 12.19, Olofsbo 56.92 12.39, Onsala 57.41 12.01, " +
            "Oskarström 56.80 12.97, Ringhals 57.26 12.12, Rolfstorp 57.15 12.45, Rydöbruk 56.96 13.13, " +
            "Ränneslöv 56.45 13.07, Röda holme 57.37 11.98, Sennan 56.77 12.98, Simlångsdalen 56.72 13.13, " +
            "Skedala 56.69 12.97, Skottorp 56.45 12.96, Skällinge 57.18 12.47, Skällåkra 57.26 12.12, " +
            "Slöinge 56.85 12.69, Steninge 56.77 12.63, Tofta 57.17 12.29, Torkelstorp 57.45 12.11, " +
            "Torpa 57.19 12.28, Torstorp 57.13 12.46, Torup 56.95 13.07, Trönninge 56.62 12.94, " +
            "Trönningenäs 57.15 12.24, Tvååker 57.04 12.40, Tångaberg 57.18 12.22, Ugglarp 56.83 12.61, " +
            "Ullared 57.14 12.72, Unnaryd 56.96 13.53, Valinge 57.18 12.37, Vallberga 56.47 13.02, " +
            "Vallda 57.48 11.98, Veddige 57.27 12.34, Veinge 56.56 13.07, Vessigebro 56.98 12.66, " +
            "Villshärad 56.69 12.70, Vinberg 56.95 12.54, Våxtorp 56.42 13.12, Väröbacka 57.24 12.19, " +
            "Västra Hagen 57.43 11.94, Västra Hanhals 57.45 12.08, Ysby 56.49 13.12, Åled 56.74 12.95, " +
            "Årnäs 57.20 12.20, Årstad 56.92 12.68, Åsa 57.35 12.11, Åsby 57.23 12.30, Älvsered 57.24 12.87, " +
            "Ätran 57.12 12.95, Östra Hanhals 57.45 12.11",
    "Jämtland" to "Aspås 63.37 14.48, Backe 63.81 16.41, Björnänge 63.38 13.15, Bruksvallarna 62.64 12.43, " +
            "Dvärsätt 63.30 14.47, Fillsta 63.15 14.52, Funäsdalen 62.55 12.54, Fåker 62.98 14.58, " +
            "Föllinge 63.67 14.61, Genvalla 63.15 14.52, Gäddede 64.50 14.14, Gällö 62.91 15.23, " +
            "Hackås 62.93 14.52, Hallen 63.18 14.08, Hammerdal 63.57 15.37, Hara 63.04 14.46, Hede 62.41 13.51, " +
            "Hissmofors 63.33 14.47, Hoverberg 62.81 14.45, Hålland 63.31 13.31, Häggenås 63.39 14.89, " +
            "Järpen 63.35 13.46, Kaxås 63.50 13.90, Klövsjö 62.53 14.19, Kälarne 62.98 16.09, " +
            "Lillhärdal 61.85 14.06, Lit 63.32 14.84, Marieby 63.10 14.73, Myrviken 63.00 14.33, " +
            "Målsta 63.15 14.52, Månsta 62.98 14.58, Mörsil 63.31 13.66, Norr-Hede 62.42 13.53, " +
            "Nälden 63.35 14.25, Näsviken 63.85 15.53, Orrviken 63.10 14.44, Pilgrimstad 62.96 15.04, " +
            "Rossön 63.92 16.33, Rödön 63.25 14.41, Slandrom 63.13 14.64, Stugun 63.17 15.61, " +
            "Tandsbyn 63.01 14.73, Trångsviken 63.33 14.02, Ulvkälla 62.02 14.37, Undersåker 63.32 13.25, " +
            "Vaplan 63.34 14.22, Vemdalen 62.45 13.86, Västra Bispgården 63.03 16.63, Ytterhogdal 62.17 14.94, " +
            "Ytterån 63.32 14.16, Ålsta 62.98 14.58, Ås 63.24 14.57, Åsarne 62.65 14.37, " +
            "Åssjöns norra strand 63.24 14.54, Änge 63.46 14.07, Ängsmon 63.14 14.76, " +
            "Östra Bispgården 63.01 16.67",
    "Jönköping" to "Alboga 57.95 14.42, Anderstorp 57.28 13.63, Anneberg 57.72 14.80, Bankeryd 57.86 14.12, " +
            "Barnarp 57.71 14.18, Björköby 57.52 14.91, Bodafors 57.51 14.70, Bondstorp 57.59 13.92, " +
            "Bor 57.11 14.17, Bosgård 57.84 14.28, Bottnaryd 57.77 13.83, Bredaryd 57.17 13.74, " +
            "Broaryd 57.12 13.26, Bruzaholm 57.64 15.27, Burseryd 57.20 13.29, Ekenässjön 57.49 15.02, " +
            "Fagerhult 58.00 14.12, Flisby 57.78 14.80, Forserum 57.70 14.47, Forsheda 57.16 13.83, " +
            "Fredriksdal 57.62 14.60, Frinnaryd 57.93 14.82, Furusjö 57.93 13.96, Gissebo 57.84 14.28, " +
            "Grimstorp 57.56 14.70, Gripenberg 57.99 14.85, Gränna 58.02 14.47, Hedenstorp 57.76 14.09, " +
            "Hestra 57.45 13.59, Hillerstorp 57.31 13.89, Hjältevad 57.63 15.35, Hok 57.52 14.28, " +
            "Holsbybrunn 57.44 15.20, Horda 57.04 14.26, Hult 57.64 15.13, Hulukvarn 57.76 14.09, " +
            "Hånger 57.08 13.97, Hätte 58.03 15.04, Ingatorp 57.64 15.41, Kaxholmen 57.85 14.30, " +
            "Klevshult 57.35 14.10, Korsberga 57.30 15.12, Kulltorp 57.26 13.79, Kvillsfors 57.41 15.50, " +
            "Kärda 57.17 13.92, Landsbro 57.37 14.90, Lanna 57.22 13.78, Lekeryd 57.77 14.42, " +
            "Malmbäck 57.58 14.46, Mariannelund 57.61 15.57, Myresjö 57.39 14.96, Nissafors 57.41 13.64, " +
            "Norraby 58.06 15.00, Odensjö 57.71 14.18, Ormaryd 57.66 14.83, Reftele 57.17 13.60, " +
            "Rudu 57.84 14.28, Ryd 57.73 13.87, Rydaholm 56.98 14.31, Rörvik 57.24 14.58, Sandhem 57.99 13.77, " +
            "Sandvik 58.03 15.04, Seglarvik 58.03 15.04, Sjunnen 57.44 15.17, Skede 57.47 15.18, " +
            "Skeppshult 57.12 13.38, Skillingaryd 57.44 14.09, Skärstad 57.89 14.37, Smålandsstenar 57.16 13.41, " +
            "Solberga 57.73 14.75, Sommen 58.14 14.97, Stensjön 57.58 14.82, Stockaryd 57.32 14.59, " +
            "Sundhultsbrunn 57.93 14.91, Taberg 57.67 14.09, Tenhult 57.71 14.32, Tovrida udde 57.75 14.39, " +
            "Tunnerstad 58.05 14.34, Tuveryd 57.95 14.42, Tånnö 57.10 14.05, Törestorp 57.30 13.85, " +
            "Ulvstorp 57.76 14.09, Vrigstad 57.35 14.48, Västersjön 57.76 14.09, Åminne 57.12 14.01, " +
            "Ånaryd 57.95 14.42, Äng 57.69 14.57, Öggestorp 57.72 14.38, Ölmstad 57.92 14.40, Örserum 58.01 14.58",
    "Kalmar" to "Algutsrum 56.68 16.53, Alsterbro 56.94 15.91, Ankarsrum 57.70 16.33, Berga 57.22 16.03, " +
            "Bergkvara 56.39 16.08, Blomstermåla 56.97 16.35, Bockara 57.26 16.07, Bäckebo 56.89 16.07, " +
            "Degerhamn 56.36 16.42, Drag 56.78 16.42, Dunö 56.64 16.27, Dörby 56.64 16.67, Edsbruk 58.02 16.47, " +
            "Emsfors 57.14 16.46, Figeholm 57.37 16.55, Fliseryd 57.13 16.26, Flygsfors 56.84 15.78, " +
            "Frödinge 57.70 16.01, Fågelfors 57.21 15.84, Fårbo 57.38 16.49, Färjestaden 56.65 16.48, " +
            "Gamleby 57.90 16.40, Glömminge 56.70 16.51, Gullringen 57.80 15.71, Gunnebo 57.72 16.53, " +
            "Gårdby 56.60 16.64, Haga park 56.57 16.41, Hagby 56.55 16.19, Halltorp 56.50 16.10, " +
            "Hjorted 57.62 16.31, Johansfors 56.70 15.53, Järnforsen 57.41 15.62, Kastlösa 56.45 16.43, " +
            "Kristdala 57.40 16.20, Kristvallabrunn 56.78 16.05, Lindsdal 56.73 16.30, Ljungbyholm 56.63 16.17, " +
            "Loftahammar 57.90 16.70, Långasjö 56.58 15.45, Läckeby 56.78 16.29, Löttorp 57.18 17.01, " +
            "Målilla 57.38 15.80, Mörlunda 57.32 15.87, Norra Möckleby 56.64 16.67, Oknö 57.01 16.51, " +
            "Orrefors 56.84 15.75, Piperskärr 57.78 16.63, Påryd 56.57 15.92, Påskallavik 57.16 16.46, " +
            "Revsudden 56.78 16.48, Rinkabyholm 56.65 16.26, Rockneby 56.80 16.35, Rosenfors 57.36 15.84, " +
            "Ruda 57.11 16.11, Rälla 56.77 16.57, Silverdalen 57.54 15.75, Skogsby 56.64 16.52, " +
            "Smedby 56.68 16.26, Stora Frö 56.57 16.41, Storebro 57.59 15.84, Strandskogen 56.70 16.51, " +
            "Stångehamn 57.23 16.49, Söderåkra 56.45 16.06, Södra Vi 57.74 15.79, Timmernabben 56.97 16.44, " +
            "Trekanten 56.70 16.12, Tuna 57.58 16.11, Tvärskog 56.62 16.04, Vassmolösa 56.59 16.16, " +
            "Vena 57.52 15.97, Vickleby 56.59 16.47, Virserum 57.32 15.58, Vissefjärda 56.54 15.59, " +
            "Åmunnen 56.63 16.24, Örsjö 56.70 15.75, Överum 57.99 16.31",
    "Kronoberg" to "Alstermo 56.97 15.65, Angelstad 56.83 13.76, Björnö 57.17 14.61, Braås 57.06 15.05, " +
            "Diö 56.65 14.24, Eneryda 56.70 14.34, Furuby 56.85 15.03, Gemla 56.87 14.64, Grimslöv 56.74 14.54, " +
            "Hjortsberga 56.91 14.45, Hovmantorp 56.78 15.14, Ingelstad 56.74 14.92, Konga 56.50 15.12, " +
            "Kosta 56.84 15.40, Kånna 56.78 13.91, Lagan 56.92 13.99, Lammhult 57.17 14.58, " +
            "Lenhovda 57.00 15.29, Liatorp 56.65 14.24, Lidhult 56.83 13.44, Linneryd 56.66 15.13, " +
            "Moheda 57.00 14.57, Norrhult-Klavreström 57.13 15.16, Nöbbele 56.69 15.03, Rottne 57.02 14.89, " +
            "Ryd 56.46 14.69, Ryssby 56.86 14.16, Rävemåla 56.56 15.26, Skruv 56.68 15.37, " +
            "Strömsnäsbruk 56.55 13.73, Torpsbruk 57.03 14.57, Traryd 56.58 13.75, Tävelsås 56.77 14.83, " +
            "Urshult 56.53 14.81, Vislanda 56.79 14.45, Vittaryd 56.97 13.94, Väckelsång 56.64 14.92, " +
            "Åby 57.02 14.78, Åryd 56.83 14.98, Älghult 57.01 15.57, Öja 56.85 14.62",
    "Norrbotten" to "Antnäs 65.57 21.80, Avan 65.68 21.80, Bensbyn 65.64 22.24, Bergnäset 65.57 22.10, " +
            "Bergsviken 65.31 21.39, Björsbyn 65.64 22.14, Blåsmark 65.27 21.29, Bredviken 65.83 23.21, " +
            "Brändön 65.70 22.34, Buddbyn 65.86 21.69, Bälinge 65.63 21.93, Böle 65.38 21.32, " +
            "Ersnäs 65.53 21.80, Gammelgården 65.88 23.04, Gammelstaden 65.63 22.03, Glommersträsk 65.26 19.64, " +
            "Hakkas 66.92 21.57, Harads 66.09 20.95, Heden 65.82 21.59, Hedenäset 66.23 23.68, " +
            "Hemmingsmark 65.22 21.28, Hortlax 65.28 21.41, Hällbacken 65.63 22.20, Jukkasjärvi 67.85 20.60, " +
            "Junosuando 67.43 22.50, Juoksengi 66.56 23.84, Jävre 65.15 21.49, Kallax 65.52 22.05, " +
            "Kangos 67.49 22.66, Karesuando 68.44 22.46, Karlsvik 65.60 22.07, Klöverträsk 65.64 21.41, " +
            "Kopparnäs 65.40 21.48, Korpilombolo 66.85 23.05, Korsträsk 65.67 20.87, Koskullskulle 67.19 20.74, " +
            "Kuttainen 68.38 22.82, Lillpite 65.37 21.15, Malmberget östra 67.17 20.69, Måttsund 65.54 21.91, " +
            "Nikkala 65.80 23.92, Norra Bredåker 65.90 21.36, Norrfjärden 65.42 21.50, Nyborg 65.79 23.18, " +
            "Persön 65.74 22.16, Porjus 66.96 19.82, Pålänge 65.82 22.89, Risögrund 65.81 23.25, " +
            "Roknäs 65.34 21.20, Rosvik 65.43 21.69, Rutvik 65.67 22.08, Råneå 65.86 22.30, Sangis 65.86 23.50, " +
            "Sattajärvi 67.07 23.35, Seskarö 65.74 23.74, Sinksundet 65.63 22.20, Sjulsmark 65.52 21.49, " +
            "Sundom 65.77 22.27, Svappavaara 67.65 21.06, Svartbyn 66.27 22.84, Svensbyn 65.31 21.24, " +
            "Sävast 65.76 21.74, Södra Sunderbyn 65.66 21.94, Tallvik 66.34 22.83, Tjautjas 67.32 20.73, " +
            "Trångforsen 65.82 21.59, Töre 65.91 22.65, Unbyn 65.71 21.75, Vidsel 65.83 20.52, " +
            "Vistträsk 65.69 20.65, Vittangi 67.68 21.64, Vittjärv 65.85 21.58, Vuollerim 66.43 20.62",
    "Skåne" to "Abbekås 55.40 13.60, Allerum 56.12 12.69, Alstad 55.45 13.21, Anderslöv 55.44 13.32, " +
            "Annelöv 55.83 13.02, Arild 56.26 12.59, Arkelstorp 56.17 14.29, Arrie 55.51 13.08, " +
            "Asmundtorp 55.89 12.95, Ballingslöv 56.21 13.85, Balsby 56.08 14.21, Bara 55.58 13.18, " +
            "Barsebäck 55.77 12.96, Barsebäckshamn 55.76 12.91, Baskemölla 55.59 14.31, " +
            "Beddingestrand 55.37 13.45, Bergströmshusen 55.68 13.17, Billeberga 55.88 13.00, " +
            "Billinge 55.97 13.33, Bjärnum 56.29 13.71, Bjärred 55.72 13.03, Bjärsjölagård 55.72 13.69, " +
            "Björnås 56.12 12.97, Bleckstorp 55.51 13.66, Blentarp 55.58 13.59, Borrby 55.46 14.18, " +
            "Brantevik 55.52 14.34, Brösarp 55.72 14.10, Bunkeflostrand 55.55 12.92, " +
            "Burlövs egnahem 55.64 13.10, Bäckaskog 56.05 14.33, Dalby 55.66 13.36, Degeberga 55.83 14.09, " +
            "Domsten 56.12 12.61, Dösjebro 55.82 13.03, Ekeby 56.00 12.98, Eket 56.25 13.19, " +
            "Emmaljunga 56.40 13.65, Everöd 55.90 14.09, Farhult 56.22 12.72, Finja 56.17 13.70, " +
            "Fjälkinge 56.04 14.27, Fleninge 56.11 12.79, Flyinge 55.75 13.37, Flädie 55.73 13.07, " +
            "Furuboda 55.85 14.22, Furulund 55.78 13.09, Färlöv 56.07 14.09, Förslöv 56.35 12.82, " +
            "Gantofta 55.99 12.80, Genarp 55.60 13.40, Gessie Villastad 55.50 12.95, Glemmingebro 55.45 14.02, " +
            "Glimåkra 56.31 14.14, Glumslöv 55.94 12.81, Grevie 56.38 12.79, Gröstorp 55.56 14.31, " +
            "Gualöv 56.05 14.42, Gunnarstorp 56.10 12.93, Gårdstånga 55.76 13.32, Gärds Köpinge 55.94 14.16, " +
            "Gärsnäs 55.55 14.18, Hammar 56.03 14.20, Hammenhög 55.50 14.15, Hanaskog 56.16 14.09, " +
            "Harlösa 55.72 13.53, Hasslarp 56.14 12.81, Hemmestorp 55.62 13.54, Hittarp 56.09 12.65, " +
            "Hjärnarp 56.31 12.92, Hjärup 55.67 13.14, Hofterup 55.81 12.98, Holmeja 55.55 13.27, " +
            "Huaröd 55.84 13.97, Humlamaden 55.62 13.54, Hurva 55.79 13.44, Hyllinge 56.10 12.86, " +
            "Häljalt 56.20 13.36, Häljarp 55.85 12.91, Härslöv 55.93 12.87, Hästveda 56.29 13.94, " +
            "Höja 56.23 12.93, Hököpinge 55.49 13.01, Höllviken 55.41 12.95, Immeln 56.21 14.25, " +
            "Ingelsträde 56.19 12.63, Jonstorp 56.23 12.67, Järavallen 55.79 12.95, Karups sommarby 55.59 13.64, " +
            "Kattarp 56.14 12.78, Killeberg 56.48 14.09, Killhult 55.87 13.86, Kivik 55.68 14.22, " +
            "Klagstorp 55.39 13.37, Klippans bruk 56.12 13.15, Klågerup 55.59 13.25, Knislinge 56.19 14.08, " +
            "Kungshult 55.85 13.41, Kurland 55.38 13.09, Kvidinge 56.13 13.05, Kvärlöv 55.84 12.99, " +
            "Kyrkheddinge 55.65 13.26, Kågeröd 56.00 13.09, Köpingebro 55.46 13.93, Lerbäckshult 56.33 12.98, " +
            "Lilla Harrie 55.79 13.20, Linderöd 55.93 13.82, Ljungbyhed 56.07 13.24, Ljunghusen 55.41 12.95, " +
            "Lunnarp 55.54 14.04, Löberöd 55.78 13.52, Löddeköpinge 55.76 13.00, Löderup 55.44 14.11, " +
            "Lönsboda 56.40 14.32, Lövestad 55.65 13.89, Mala 56.24 13.71, Margretetorp 56.34 12.90, " +
            "Marieholm 55.86 13.16, Mjöhult 56.18 12.68, Munka-Ljungby 56.26 12.97, Munkebäck 55.87 12.95, " +
            "Mölle 56.28 12.50, Mörarp 56.06 12.88, Nordanå 55.62 13.13, Norra Rörum 56.02 13.51, " +
            "Nybrostrand 55.43 13.94, Nyehusen 55.85 14.22, Näsum 56.18 14.50, Oderljunga 56.20 13.36, " +
            "Onslunda 55.60 14.05, Osbyholm 55.85 13.61, Oxie 55.54 13.09, Påarp 56.02 12.81, " +
            "Revinge 55.73 13.46, Rinkaby 55.98 14.27, Rydebäck 55.97 12.77, Rydsgård 55.47 13.59, " +
            "Rynge 55.46 13.65, Rögla 55.51 13.66, Rögle 56.20 12.77, Röke 56.24 13.52, Röstånga 56.00 13.29, " +
            "Sandskogen 55.76 12.98, Sankt Olof 55.64 14.13, Saxtorpsskogen 55.83 12.94, Sibbhult 56.27 14.20, " +
            "Sjörröd 56.14 13.73, Skanör med Falsterbo 55.40 12.85, Skegrie 55.41 13.08, " +
            "Skepparslöv 56.02 14.06, Skillinge 55.46 14.26, Skivarp 55.43 13.57, Skumparp 55.54 12.97, " +
            "Skåne-Tranås 55.62 14.00, Skånes-Fagerhult 56.37 13.47, Smedstorp 55.55 14.12, " +
            "Smygehamn 55.35 13.37, Snogeröd 55.84 13.49, Spjutstorp 55.58 14.01, Stehag 55.90 13.40, " +
            "Stoby 56.18 13.83, Stockamöllan 55.95 13.37, Stora Herrestad 55.47 13.87, Strövelstorp 56.18 12.84, " +
            "Stångby 55.75 13.20, Svarte 55.43 13.71, Svenstorp 56.34 12.93, Södra Sandby 55.72 13.35, " +
            "Sösdala 56.04 13.68, Sövde 55.59 13.67, Sövestad 55.50 13.80, Teckomatorp 55.87 13.09, " +
            "Tjörnarp 55.99 13.62, Toarp 56.28 12.96, Tollarp 55.93 13.98, Torekov 56.42 12.64, " +
            "Tormestorp 56.11 13.75, Torna Hällestad 55.68 13.41, Torsebro 56.10 14.13, Trunnerup 55.51 13.66, " +
            "Tullstorp 56.33 12.98, Tuna 55.91 12.70, Tygelsjö 55.52 13.00, Tyringe 56.16 13.60, " +
            "Tågarp 55.92 12.95, Tånga 56.20 12.77, Tåstarp 56.28 12.96, Utvälinge 56.22 12.78, " +
            "Vallåkra 55.96 12.85, Vallösa 55.46 13.65, Vankiva 56.20 13.75, Vanneberga 56.00 14.36, " +
            "Veberöd 55.63 13.50, Vellinge östra 55.48 13.05, Viby 56.02 14.23, Vik 55.61 14.28, " +
            "Viken 56.15 12.58, Vinslöv 56.10 13.91, Vitaby 55.68 14.15, Vittsjö 56.34 13.66, " +
            "Vittskövle 55.86 14.15, Vollsjö 55.70 13.79, Vånga 56.17 14.37, Väggarp 55.79 13.24, " +
            "Västra Ingelstad 55.49 13.11, Västra Karaby 55.81 13.05, Västra Karup 56.41 12.73, " +
            "Västra Tommarp 55.40 13.10, Yngsjö 55.88 14.24, Åhus 55.93 14.29, Åkarp 55.65 13.11, " +
            "Åsljunga 56.31 13.37, Älmhult 55.87 13.86, Äsperöd 55.61 13.92, Ödåkra 56.10 12.75, " +
            "Önnestad 56.05 14.02, Örtofta 55.78 13.26, Össjö 56.23 13.03, Österslöv 56.10 14.25, " +
            "Östra Grevie 55.47 13.13, Östra Ljungby 56.20 13.09, Östra Sönnarslöv 55.89 14.02, " +
            "Östra Tommarp 55.54 14.24, Östra Vemmerlöv 55.59 14.23",
    "Stockholm" to "Arninge 59.47 18.13, Baldersnäs 59.23 18.47, Baltora 59.73 18.83, Bammarboda 59.52 18.49, " +
            "Bergshamra 59.63 18.63, Betsede 59.33 18.43, Björknäs 59.76 18.86, Björnömalmen 59.23 18.52, " +
            "Björnösund 59.76 18.86, Blidö 59.61 18.89, Bona 59.28 17.68, Bro 59.51 17.64, " +
            "Brohägnaden 59.76 18.40, Brottby 59.56 18.24, Bruket 59.17 18.03, Brunn 59.27 18.44, " +
            "Brunna 59.50 17.74, Båtbyggartorp 59.52 17.85, Dalarö 59.15 18.42, Djurö 59.31 18.70, " +
            "Drottningholm 59.33 17.89, Edsbro 59.89 18.49, Eke 59.70 18.40, Ekeby 59.25 17.52, " +
            "Ekedal 59.17 18.03, Ekerö sommarstad 59.28 17.74, Ekskogen 59.61 18.37, Fagerholm 59.27 18.44, " +
            "Fagersjö 59.05 17.85, Finkarby 59.22 17.31, Finsta 59.74 18.50, Fisksätra 59.29 18.26, " +
            "Fågelvik 59.27 18.44, Gansta 59.06 18.07, Gladö kvarn 59.19 17.98, Granby 59.66 17.63, " +
            "Grisslehamn 60.09 18.79, Gräddö 59.76 19.03, Grödby 59.05 17.87, Grönskan 59.23 18.47, " +
            "Hallstavik 60.05 18.60, Harva 59.52 17.85, Hattudden 59.76 18.86, Helgö bol 59.28 17.68, " +
            "Herräng 60.13 18.64, Hilleshögby 59.39 17.70, Husby 59.75 18.53, Håbo-Tibble kyrkby 59.58 17.67, " +
            "Härsby 59.70 18.40, Hästhagen 59.30 18.16, Hästängen 59.64 18.67, Hölö 59.02 17.54, " +
            "Johannesudd 59.55 18.03, Jungfrusund 59.27 17.84, Jursta 59.51 17.61, Järna 59.09 17.56, " +
            "Kagghamra tomtområde 59.12 17.78, Kallfors 59.11 17.56, Karby 59.56 18.22, Kil 59.33 18.33, " +
            "Klacknäset 59.23 18.52, Klövsta 58.95 17.91, Kopparmora 59.34 18.59, Koviksudde 59.36 18.36, " +
            "Kungens täppa 59.28 17.68, Kungsberga 59.41 17.62, Kårsta 59.66 18.27, Laggarsvik 59.48 18.52, " +
            "Landfjärden 59.04 17.98, Lidatorp 58.95 17.91, Lilla Stenby 59.38 17.52, Linanäs 59.48 18.52, " +
            "Lindholmen 59.59 18.10, Lugnet 59.25 18.54, Lurudden 59.28 17.70, Långsjötorp 59.61 18.37, " +
            "Långvik 59.23 18.52, Löwenströmska lasarettet 59.54 17.91, Malstaby 59.77 18.64, " +
            "Mellansjö 59.52 18.63, Mora 59.64 18.67, Muskö 59.00 18.13, Mälby 59.70 18.40, Mölnbo 59.05 17.43, " +
            "Nabbo 59.76 19.03, Nibble 59.06 17.62, Nolsjö 59.52 18.63, Norra Ingaröstrand 59.27 18.52, " +
            "Norra Lagnö 59.35 18.41, Norra Muskö 59.02 18.16, Norra Riksten 59.18 17.92, " +
            "Norra Vindö 59.36 18.66, Nygårds hagar 59.22 17.28, Nysättra 59.81 18.90, Näs 59.47 18.25, " +
            "Oxnö 58.87 17.84, Parksidan 59.28 17.85, Pershagen 59.15 17.66, Resarö 59.43 18.33, " +
            "Riala 59.63 18.53, Rimbo 59.74 18.36, Rimsjöhöjden 59.15 17.45, Rindö 59.40 18.40, " +
            "Rosersberg 59.57 17.88, Runsten 59.12 17.94, Rydbo 59.46 18.19, Rånäs 59.80 18.30, " +
            "Räknäs 59.34 18.44, Rättarboda 59.50 17.61, Rävsnäs 59.76 19.03, Saltsjöbaden 59.28 18.29, " +
            "Sandviken 59.27 17.50, Segersäng 59.03 17.93, Sibble 59.11 17.75, Sittesta 58.98 17.92, " +
            "Skarpö 59.41 18.38, Skeviksstrand 59.36 18.36, Skälsmara 59.25 18.54, Slottshagen 59.28 17.68, " +
            "Smidö 59.47 17.55, Solberga 59.50 18.35, Solsidan 59.28 17.85, Sorunda 59.02 17.82, " +
            "Spillersboda 59.70 18.86, Stava 59.50 18.23, Stavsnäs 59.28 18.66, Stenhamra 59.33 17.69, " +
            "Steninge 59.61 17.80, Steningehöjden 59.62 17.80, Stensättra tomtområde 59.23 17.41, " +
            "Sticklinge udde 59.39 18.11, Stora Vika 58.96 17.79, Storholmen 59.40 18.14, Strömma 59.29 18.52, " +
            "Sundby 59.29 17.72, Svanberga 59.84 18.67, Svinninge 59.44 18.27, Svärdsö 58.87 17.84, " +
            "Sänsjö 59.73 18.83, Sättra 59.62 18.43, Söderby 59.06 18.07, Söderby-Karl 59.89 18.70, " +
            "Södersvik 59.75 18.92, Södra Vindö 59.33 18.72, Tranholmen 59.38 18.09, Tranvik 59.76 18.40, " +
            "Troxhammar 59.32 17.77, Tumba 59.19 17.79, Tuna 59.25 17.47, Tureholm 59.32 17.73, " +
            "Turinge 59.20 17.44, Tynningö 59.38 18.39, Täljö 59.47 18.25, Vattubrinken 59.24 17.58, " +
            "Vedhamn 59.23 18.47, Venngarn 59.65 17.72, Vidbynäs 59.20 17.44, Vidja 59.20 18.06, " +
            "Viksberg 59.24 17.62, Viksäter 59.24 17.62, Väländan 59.11 17.99, Västerhaninge 59.12 18.09, " +
            "Ådran 59.15 18.01, Årsta Havsbad 59.09 18.17, Älgeby 59.61 18.37, Älgö 59.27 18.34, " +
            "Älmsta 59.97 18.81, Älvnäs 59.29 17.77, Älvsala 59.31 18.64, Ängsvik 59.36 18.51, " +
            "Ölsta 59.41 17.66, Ösby 59.70 18.40, Ösmo 58.99 17.90, Östorp 59.15 18.01",
    "Södermanland" to "Abborrberget 59.39 17.04, Alberga 59.28 16.11, Baggetorp 59.01 16.07, Bergshammar 58.74 16.92, " +
            "Bettna 58.91 16.64, Bie 59.09 16.21, Björkvik 58.84 16.53, Björnlunda 59.06 17.16, " +
            "Bälgviken 59.25 16.46, Enstaberga 58.75 16.85, Forssjö 58.95 16.29, Gredbylund 59.36 16.56, " +
            "Hensta 59.44 16.53, Husby 59.37 17.25, Hållsta 59.29 16.45, Hällberga 59.32 16.60, " +
            "Hällbybrunn 59.39 16.42, Hälleforsnäs 59.15 16.50, Härad 59.36 16.90, Högsjö 59.03 15.67, " +
            "Jönåker 58.74 16.73, Kalkudden 59.27 17.28, Kjulaås 59.39 16.68, Kolsta 59.44 16.53, " +
            "Kullersta 59.44 16.53, Kvegerö 58.93 17.37, Lagnöviken 58.87 17.55, Läppe 59.13 15.81, " +
            "Malmköping 59.13 16.73, Mariefred 59.27 17.22, Marielund 59.25 17.18, Marmorbyn 59.05 16.07, " +
            "Mellösa 59.10 16.56, Merlänna 59.28 16.98, Nävekvarn 58.63 16.80, Odlaren 59.36 16.56, " +
            "Orrhammar 59.08 16.56, Sanda 59.42 16.98, Sjösa 58.78 17.09, Skiftinge 59.39 16.54, " +
            "Sköldinge 59.03 16.45, Sparreholm 59.07 16.82, Stallarholmen 59.36 17.20, Stavsjö 58.73 16.44, " +
            "Stensund 58.90 17.60, Stigtomta 58.80 16.78, Stjärnhov 59.08 17.00, Strångsjö 58.90 16.20, " +
            "Sund 58.96 17.41, Sundbyholm 59.44 16.61, Svalsta 58.74 16.87, Torshälla 59.43 16.46, " +
            "Tumbo 59.42 16.34, Tuna 59.37 17.25, Tystberga 58.85 17.24, Udden 59.43 16.42, " +
            "Vagnhärad 58.95 17.48, Valla 59.02 16.38, Vrena 58.86 16.70, Västerljung 58.92 17.45, " +
            "Åda 58.93 17.56, Åkers styckebruk 59.26 17.10, Ålberga 58.72 16.58, Ärla 59.28 16.68, " +
            "Äsköping 59.15 16.07, Örstig 58.73 17.07",
    "Uppsala" to "Almunge 59.87 18.05, Alsike 59.75 17.78, Alunda 60.07 18.08, Björklinge 60.03 17.55, " +
            "Blackstalund 59.97 17.38, Bredsand 59.59 17.08, Bälinge 59.95 17.54, Danmark 59.83 17.75, " +
            "Dannemora 60.20 17.86, Edeby 59.71 17.73, Fjärdhundra 59.78 16.92, Funbo 59.85 17.87, " +
            "Gamla Nynäs 59.62 17.08, Gimo 60.17 18.18, Grillby 59.63 17.26, Gunsta 59.85 17.83, " +
            "Gårdskär 60.61 17.58, Gåvsta 59.94 17.88, Haga 59.60 17.05, Harbo 60.11 17.20, " +
            "Hargshamn 60.17 18.47, Hummelsta 59.63 16.94, Håga 59.84 17.58, Häggeby 59.66 17.54, " +
            "Jälla 59.91 17.73, Järlåsa 59.89 17.20, Karlholmsbruk 60.52 17.63, Kivinge 59.64 17.46, " +
            "Knutby 59.91 18.26, Krägga 59.61 17.40, Lillkyrka 59.56 17.25, Läby 60.09 17.56, Länna 59.87 17.95, " +
            "Lövstalöt 59.96 17.58, Marielund 59.85 17.89, Marma 60.49 17.43, Mehedeby 60.45 17.40, " +
            "Morgongåva 59.93 16.96, Månkarbo 60.23 17.46, Märsön 59.52 17.01, Ramstalund 59.80 17.44, " +
            "Råby 59.53 17.50, Selknä 59.85 17.89, Skoby 60.03 18.02, Skolsta 59.66 17.24, Skutskär 60.63 17.41, " +
            "Skyttorp 60.08 17.74, Skärplinge 60.47 17.76, Skölsta 59.88 17.75, Slottsskogen 59.69 17.61, " +
            "Storvreta 59.96 17.70, Sydöstra Fullerö 59.94 17.68, Sävja 59.82 17.70, Söderfors 60.39 17.24, " +
            "Söderskogen 59.68 17.60, Tobo 60.26 17.66, Tuna 60.02 18.07, Tärnsjö 60.16 16.93, " +
            "Upplanda 60.22 17.73, Vattholma 60.02 17.74, Vattholma västra 60.02 17.73, Vibyäng 59.55 17.48, " +
            "Vittinge 59.90 17.06, Vreta 59.77 17.60, Vångelsta 59.81 17.53, Vänge 59.86 17.44, " +
            "Ytternäs 59.77 17.60, Åkersberg 59.64 17.14, Älvkarleö 60.54 17.42, Örbyhus 60.23 17.71, " +
            "Öregrund 60.33 18.45, Örsundsbro 59.73 17.31, Örsundsbro norra 59.74 17.33, " +
            "Österbybruk 60.20 17.90, Östervåla 60.18 17.18, Övergran 59.63 17.48",
    "Värmland" to "Alster 59.40 13.62, Bergsäng 60.11 13.57, Björneborg 59.24 14.25, Bäckhammar 59.16 14.19, " +
            "Deje 59.61 13.47, Dyvelsten 59.51 13.44, Eda Glasbruk 59.92 12.26, Edane 59.63 12.82, " +
            "Edsvalla 59.44 13.21, Edsvalla Övre bruket 59.45 13.22, Ekshärad 60.17 13.49, Fagerås 59.52 13.22, " +
            "Geijersholm 60.07 13.73, Gunnarskog 59.82 12.57, Högboda 59.56 13.05, Jössefors 59.67 12.50, " +
            "Klässbol 59.54 12.74, Koppom 59.71 12.15, Kyrksten 59.44 14.39, Lesjöfors 59.98 14.18, " +
            "Lysvik 60.02 13.14, Molkom 59.60 13.72, Norsbron 59.40 13.23, Nykroppa 59.62 14.30, " +
            "Oleby 60.13 13.04, Rottneros 59.79 13.11, Rud 59.31 13.59, Råda 60.01 13.59, Råtorp 59.41 13.49, " +
            "Segmon 59.27 13.04, Skattkärr 59.41 13.67, Skoghall 59.33 13.50, Skåre 59.44 13.43, " +
            "Slottsbron 59.32 13.10, Stöllet 60.41 13.27, Sulvik 59.68 12.40, Sunnemo 59.89 13.72, " +
            "Svanskog 59.18 12.55, Sysslebäck 60.72 12.87, Tye 59.35 13.56, Töcksfors 59.51 11.84, " +
            "Uddeholm 60.02 13.62, Uddheden 59.95 12.91, Vallargärdet 59.47 13.57, Vidöåsen 59.34 13.45, " +
            "Vålberg 59.39 13.18, Värmlandsbro 59.19 13.03, Väse 59.38 13.85, Västra Ämtervik 59.73 13.14, " +
            "Åmotfors 59.77 12.36, Älvåker 59.41 13.49, Ölme 59.36 14.01",
    "Västerbotten" to "Bastuträsk 64.79 20.04, Boliden 64.87 20.38, Boviken 63.64 20.00, Boviksbadet 64.78 21.12, " +
            "Brännland 63.87 20.07, Brännäset 63.64 20.00, Bullmark 64.03 20.48, Bureå 64.62 21.21, " +
            "Burträsk 64.52 20.65, Bygdeå 64.06 20.86, Bygdsiljum 64.36 20.51, Byske 64.95 21.21, " +
            "Degernäs 63.77 20.26, Djäkneböle 63.77 20.05, Drängsmark 64.92 20.95, " +
            "Ersmark (Skellefteå) 64.85 20.90, Ersmark (Umeå) 63.89 20.32, Frostkåge 64.87 21.01, " +
            "Hedlunda 64.54 18.72, Hemavan 65.82 15.09, Hissjön 63.94 20.16, Holmsund 63.70 20.37, " +
            "Hällnäs 64.31 19.62, Hörnefors 63.63 19.91, Innertavle 63.81 20.41, Jörn 65.06 20.04, " +
            "Kassjö 63.93 20.01, Klutmark 64.73 20.73, Kusmark 64.88 20.81, Kåge 64.84 20.98, " +
            "Lögdeå 63.55 19.39, Lövånger 64.37 21.31, Medle 64.74 20.75, Myckle 64.75 20.84, " +
            "Norrmjöle 63.66 20.12, Obbola 63.70 20.31, Ostvik 64.88 21.07, Rundvik 63.54 19.44, " +
            "Rusksele 64.81 18.90, Röbäck 63.80 20.20, Skelleftehamn 64.69 21.24, Stackgrönnan 64.71 21.11, " +
            "Stensele 65.07 17.14, Stöcke 63.74 20.23, Stöcksjö 63.77 20.20, Svedjan 63.76 20.18, " +
            "Sävar 63.90 20.55, Södra Bergsbyn 64.71 21.11, Sörfors 63.87 20.04, Sörmjöle 63.68 20.00, " +
            "Tavelsjö 64.04 20.06, Tvärålund 64.10 19.67, Täfteå 63.84 20.48, Tärnaby 65.71 15.28, " +
            "Ursviken 64.71 21.17, Vännäsby 63.92 19.82, Yttersjö 63.78 19.99, Ånäset 64.28 21.05, " +
            "Örviken 64.67 21.19, Överboda 63.85 19.93",
    "Västernorrland" to "Alby 62.50 15.48, Allsta 62.33 17.21, Billsta 63.33 18.51, Bjästa 63.20 18.50, Björna 63.55 18.60, " +
            "Bollstabruk 62.99 17.69, Bredbyn 63.45 18.11, Bullås 62.44 17.47, Docksta 63.05 18.33, " +
            "Fränsta 62.50 16.12, Gideå 63.48 18.97, Gottne 63.43 18.43, Hartungviken 62.38 17.52, " +
            "Hovid 62.48 17.38, Husum 63.33 19.16, Indal 62.57 17.12, Junsele 63.70 16.88, Klingsta 62.33 17.21, " +
            "Klockestrand 62.88 17.91, Kovland 62.46 17.16, Kvissleby 62.30 17.41, Köpmanholmen 63.17 18.57, " +
            "Liden 62.70 16.80, Ljungaverk 62.50 16.12, Lucksta 62.30 17.05, Lugnvik 62.93 17.91, " +
            "Lunde 62.88 17.86, Långsele 63.18 17.06, Matfors 62.35 17.03, Mellansel 63.43 18.31, " +
            "Moliden 63.38 18.45, Nedansjö 62.38 16.83, Njurundabommen 62.27 17.38, Nordingrå 62.93 18.28, " +
            "Norrstig 62.66 17.86, Nyland 63.01 17.76, Näsåker 63.44 16.90, Ramsele 63.54 16.47, " +
            "Ramvik 62.81 17.87, Saltvik 62.66 17.86, Sandslån 63.02 17.80, Sidensjö 63.30 18.28, " +
            "Skatan 62.20 17.50, Slädaviken 62.44 17.47, Spikarna 62.38 17.52, Stockvik 62.35 17.36, " +
            "Stöde 62.41 16.58, Svartvik 62.31 17.36, Söråker 62.50 17.51, Torpshammar 62.48 16.32, " +
            "Tunbyn 62.31 17.19, Ullånger 63.01 18.18, Vattjom 62.37 17.02, Vi 62.42 17.42, " +
            "Viforsen 62.31 17.19, Vikarbodarna 62.20 17.50, Åmynnet 63.19 18.53, Ås 62.44 17.47, " +
            "Älandsbro 62.68 17.85",
    "Västmanland" to "Barkarö 59.55 16.50, Bredsdal 59.68 16.84, Dingtuna 59.57 16.39, Enhagen-Ekbacken 59.57 16.53, " +
            "Götlunda 59.35 15.67, Harkie 59.53 16.72, Hustahöjden 59.56 16.44, Irsta 59.60 16.69, " +
            "Kolbäck 59.56 16.23, Kolsva 59.60 15.85, Kvicksund 59.46 16.32, Kärsta 59.68 16.84, " +
            "Lycksta 59.69 16.56, Malmen 59.55 16.67, Medåker 59.45 15.75, Munga 59.74 16.52, " +
            "Munktorp 59.53 16.14, Möklinta 60.08 16.54, Ramnäs 59.77 16.20, Ransta 59.81 16.64, " +
            "Riddarhyttan 59.81 15.54, Salbohed 59.91 16.35, Skultuna 59.72 16.43, Strömsholm 59.53 16.24, " +
            "Sätra Brunn 59.86 16.44, Södra Hallstahammar 59.60 16.21, Sörstafors 59.58 16.21, " +
            "Tidö-Lindö 59.51 16.53, Tillberga 59.68 16.62, Tortuna 59.68 16.72, Valskog 59.44 15.94, " +
            "Virsbo 59.87 16.05, Västerfärnebo 59.95 16.28, Västra Hallstahammar 59.62 16.20, " +
            "Örtagården 59.56 16.47",
    "Västra Götaland" to "Alvhem 58.00 12.17, Ambjörnarp 57.42 13.29, Ammenäs 58.31 11.83, Angered 57.79 12.09, " +
            "Annelund 57.99 13.07, Aplared 57.65 13.07, Ardala 58.36 13.34, Arentorp 58.24 12.87, " +
            "Artorp 58.25 12.35, Arvidsvik 57.89 11.60, Asperö 57.65 11.80, Assmundtorp 57.78 11.93, " +
            "Axvall 58.39 13.57, Backa 58.34 11.65, Banken 57.91 11.96, Berg 58.34 11.65, Berghem 57.46 12.59, " +
            "Billingsfors 58.98 12.25, Björboholm 57.87 12.32, Björketorp 57.43 12.53, Björkö 57.73 11.68, " +
            "Björnåsen 57.57 12.05, Bleket 57.95 11.57, Blidsberg 57.93 13.49, Bogryd 57.61 12.80, " +
            "Borgstena 57.88 13.02, Bosnäs 57.68 12.87, Bovallstrand 58.47 11.33, Brastad 58.37 11.47, " +
            "Bredared 57.80 12.90, Bremnäs 57.87 11.73, Bråbacka 58.46 14.23, Brålanda 58.56 12.35, " +
            "Brännö 57.64 11.78, Bäckefors 58.81 12.16, Dals Långed 58.93 12.30, Dals Rostock 58.71 12.35, " +
            "Dalsjöfors 57.72 13.11, Dalstorp 57.60 13.52, Dalum 57.90 13.47, Dammkullen 57.68 12.54, " +
            "Dannike 57.69 13.23, Dingle 58.53 11.58, Diseröd 57.93 12.03, Djupvik 57.99 11.68, " +
            "Donsö 57.61 11.79, Duvesjön 57.95 12.02, Eggby 58.43 13.65, Ekedalen 58.20 13.84, " +
            "Ellös 58.18 11.48, Emtunga 58.26 13.00, Eskilsby 57.61 12.29, Fagerfjäll 57.99 11.68, " +
            "Fagerhult 58.42 12.02, Fagersanna 58.47 14.28, Fengersfors 59.00 12.47, Filsbäck 58.49 13.25, " +
            "Fiskebäckskil 58.24 11.46, Fjällastorp 57.68 12.54, Fjällbacka 58.60 11.29, Floby 58.14 13.34, " +
            "Flygsnäs 57.61 12.38, Forsvik 58.58 14.43, Fotskäl 57.47 12.48, Fotö 57.67 11.66, " +
            "Fristad 57.81 13.01, Fritsla 57.56 12.79, Främmestad 58.24 12.67, Frändefors 58.50 12.28, " +
            "Funningen 57.68 12.87, Färdsle 58.01 12.24, Färgens östra strand 57.87 12.56, " +
            "Grebbestad 58.69 11.25, Grimsås 57.48 13.55, Groröd 58.04 12.13, Grundsund 58.22 11.42, " +
            "Gråbo 57.83 12.28, Gräfsnäs 58.08 12.49, Gudhem 58.23 13.57, Gullspång 58.98 14.10, " +
            "Gånghester 57.69 13.04, Gåre 57.97 11.66, Gällstad 57.67 13.43, Gärdhem 58.25 12.35, " +
            "Göta 58.11 12.15, Hamburgsund 58.56 11.28, Hedared 57.81 12.75, Hede 57.97 11.66, " +
            "Hedekas 58.64 11.78, Hillared 57.63 13.16, Hindås 57.71 12.45, Hjälmared 57.89 12.55, " +
            "Hjärtum 58.18 12.11, Hogstorp 58.40 11.76, Holsljunga 57.41 12.98, Horla 57.96 12.72, " +
            "Horred 57.36 12.47, Hova 58.85 14.21, Hultafors 57.70 12.73, Hulu 57.70 13.30, " +
            "Hunnebostrand 58.44 11.30, Hyssna 57.56 12.54, Hålanda 58.05 12.29, Hålta 57.90 11.81, " +
            "Hägnen 57.61 12.38, Häljeröd 57.92 12.05, Hällekis 58.63 13.44, Hällesåker 57.60 12.19, " +
            "Hällevadsholm 58.58 11.53, Hällingsjö 57.62 12.45, Hälsö 57.73 11.65, Härryda 57.70 12.29, " +
            "Höggeröd 58.27 11.75, Högsäter 58.65 12.05, Hökerum 57.84 13.28, Hönö 57.70 11.65, " +
            "Höviksnäs 58.04 11.75, Igelstorp 58.40 13.98, Ingared 57.87 12.47, Jonsered 57.75 12.17, " +
            "Jonslund 58.16 12.83, Jung 58.33 13.11, Järpås 58.38 12.97, Kalvsund 57.71 11.68, " +
            "Kamperöd 58.34 11.65, Katrinedal 58.38 12.29, Kebal 58.95 11.14, Kinnarp 58.08 13.52, " +
            "Kinnarumma 57.60 12.88, Klädesholmen 57.95 11.57, Kode 57.94 11.85, Korsberga 58.30 14.10, " +
            "Kovikshamn 57.84 11.71, Kristevik 58.32 11.70, Kungshamn 58.37 11.26, Kvänum 58.30 13.19, " +
            "Kyrkeby 57.81 11.85, Kyrkesund 58.03 11.54, Kåhög 57.75 12.15, Kållekärr 58.03 11.66, " +
            "Källby 58.51 13.30, Källby norra 58.53 13.30, Källeröd 58.04 12.13, Källö-Knippla 57.75 11.65, " +
            "Kärna 57.84 11.80, Kättilstorp 58.04 13.71, Landvetter 57.69 12.21, Lanesund 58.35 11.71, " +
            "Larv 58.19 13.13, Lerdala 58.48 13.71, Lidköping norra 58.53 13.12, Lilla Edet västra 58.14 12.11, " +
            "Limmared 57.54 13.36, Ljung 57.99 13.07, Ljungskile 58.22 11.92, Lugnås 58.65 13.70, " +
            "Lundby 57.92 11.92, Lundsbrunn 58.47 13.45, Lycke 57.87 11.73, Lyrestad 58.80 14.06, " +
            "Långared 58.05 12.52, Länghem 57.60 13.24, Lödöse 58.03 12.16, Löstorp 57.91 11.96, " +
            "Madängsholm 58.14 13.92, Magra 58.11 12.62, Malmön 58.35 11.33, Marbäck 57.74 13.42, " +
            "Marstrand 57.89 11.58, Mellby 58.45 13.02, Mjöbäck 57.31 12.88, Moholm 58.61 14.04, " +
            "Målsryd 57.69 13.04, Mölltorp 58.50 14.41, Nereby 57.81 11.85, Nitta 57.83 13.19, " +
            "Nittorp 57.55 13.49, Nolvik 57.77 11.84, Nordkroken 58.38 12.41, Nordöstra Göteborg 57.79 12.04, " +
            "Norrmannebo 57.99 12.11, Nossebro 58.19 12.72, Nya Långenäs 57.66 12.16, Nygård 58.06 12.21, " +
            "Nödinge-Nol 57.91 12.08, Odensberg 58.15 13.44, Olofstorp 57.80 12.16, Olsby 57.97 11.66, " +
            "Olsfors 57.69 12.70, Otterbäcken 58.95 14.04, Rabbalshede 58.61 11.47, Restenäs 58.23 11.88, " +
            "Risby 57.89 11.85, Rixö 58.37 11.47, Rogstorp 57.92 11.92, Rosenlund 57.52 13.34, " +
            "Rossö 58.85 11.18, Rya 57.70 12.37, Rydal 57.56 12.69, Rydboholm 57.66 12.88, Ryk 58.37 11.47, " +
            "Rångedala 57.79 13.13, Rånnaväg 57.68 13.47, Rävlanda 57.66 12.50, Rävsal 57.91 11.96, " +
            "Rönnäng 57.94 11.59, Rörtången 57.92 11.77, Rörö 57.78 11.62, Rösselvik 57.97 11.66, " +
            "Saleby 58.38 13.15, Sandared 57.72 12.79, Sandhult 57.77 12.82, Sandkullen 57.78 12.40, " +
            "Sandsjön 57.62 13.10, Sexdrega 57.58 13.12, Signehög 57.99 12.11, Sjuntorp 58.20 12.22, " +
            "Sjölanda 58.21 12.26, Sjömarken 57.70 12.83, Sjöskogen 58.28 11.84, Sjötorp 58.84 13.98, " +
            "Sjövik 57.91 12.37, Skee 58.92 11.27, Skepplanda 57.98 12.21, Skogen 58.34 11.65, " +
            "Skotthed 57.99 11.86, Skultorp 58.34 13.83, Skåpafors 59.02 12.29, Skår 58.01 12.24, " +
            "Skändla 57.78 11.93, Skärhamn 57.98 11.56, Slätthult 57.77 12.34, Smedseröd 58.37 11.81, " +
            "Snugga 57.61 12.29, Sollebrunn 58.12 12.53, Spekeröd 58.03 11.87, Stenared 57.80 12.20, " +
            "Stenaskjum 57.68 12.54, Stenstorp 58.27 13.72, Stenungsön 58.07 11.80, Stigen 58.57 12.06, " +
            "Stora Bugärde 57.65 12.39, Stora Levene 58.33 12.92, Stora Mellby 58.14 12.58, Strand 58.28 11.84, " +
            "Strandskogen 58.23 11.88, Styrsö 57.61 11.79, Stöpen 58.48 13.87, Sundsandvik 58.32 11.70, " +
            "Sundsstrand 58.32 11.88, Surte 57.84 12.02, Svaneholm 57.61 12.80, Svanesund 58.14 11.82, " +
            "Svartehallen 58.12 11.96, Svenseröd 58.04 12.13, Svenshögen 58.14 11.94, Sågarehagen 57.78 12.40, " +
            "Sågbacken 57.62 13.10, Sätila 57.54 12.44, Säve 57.80 11.92, Tidan 58.57 14.01, " +
            "Timmele 57.86 13.43, Timmersdala 58.53 13.76, Tjuvkil 57.90 11.73, Tollered 57.82 12.43, " +
            "Torbjörntorp 58.21 13.61, Torestorp 57.39 12.68, Torreby 58.45 11.60, Torskog 58.04 12.13, " +
            "Tortorp 57.99 11.86, Tråvad 58.25 13.09, Trädet 57.98 13.54, Tumlehed 57.73 11.74, " +
            "Töllsjö 57.79 12.64, Tösse 58.97 12.64, Ubbhult norra 57.60 12.40, Ucklum 58.08 11.95, " +
            "Uddebo 57.47 13.26, Ullervad 58.67 13.85, Ulvesund 58.23 11.88, Ulvåker 58.47 13.93, " +
            "Undenäs 58.66 14.40, Upphärad 58.16 12.30, Utby 58.33 11.78, Valsäng 58.04 11.59, " +
            "Varekil 58.12 11.71, Vargön 58.36 12.40, Varnhem 58.39 13.65, Vartofta 58.10 13.63, " +
            "Vedum 58.17 13.00, Vegby 57.68 13.38, Velanda 58.23 12.31, Viared 57.70 12.83, " +
            "Vinninga 58.45 13.26, Viskafors 57.63 12.86, Vrångö 57.57 11.78, Vulseröd 57.99 11.86, " +
            "Väjern 58.37 11.26, Väne-Åsaka 58.25 12.42, Väring 58.50 13.97, Värsås 58.35 14.05, " +
            "Västerbodarna 57.87 12.47, Västra Balltorp 57.63 12.00, Vävra 57.90 11.81, Ytterstad 57.83 12.20, " +
            "Åkerhög 57.84 11.71, Åsarp 58.02 13.56, Åsebyberg 57.92 11.81, Åsensbruk 58.80 12.42, " +
            "Älgarås 58.81 14.25, Älvängen 57.96 12.13, Äspered 57.76 13.18, Ödeborg 58.54 11.97, " +
            "Ödsmål 58.11 11.85, Ödsmåls mosse 57.92 11.77, Öjersjö 57.66 12.12, Örslösa 58.51 13.00, " +
            "Östad 58.77 11.56, Östadkulle 58.02 12.64, Östra Balltorp 57.63 12.02, Östra Frölunda 57.34 13.03, " +
            "Överby 58.35 11.71, Överlida 57.35 12.90, Öxabäck 57.40 12.80, Öxeryd 57.74 12.28",
    "Örebro" to "Askersby 59.15 15.47, Ekeby 59.16 15.27, Ekeby-Almby 59.26 15.34, Ervalla 59.44 15.24, " +
            "Fellingsbro 59.44 15.59, Finnerödja 58.93 14.44, Fjugesta 59.18 14.87, Frövi 59.47 15.37, " +
            "Garphyttan 59.30 14.95, Glanshammar 59.32 15.40, Gropen 59.16 14.83, Grythyttan 59.71 14.53, " +
            "Gusselby 59.64 15.22, Gyttorp 59.51 14.97, Gällersta 59.18 15.25, Gällerstafallen 59.18 15.25, " +
            "Hammar 58.81 14.96, Hampetorp 59.14 15.67, Hasselfors 59.09 14.65, Hjortkvarn 58.90 15.43, " +
            "Hovsta 59.35 15.23, Labbsand 59.30 14.57, Latorpsbruk 59.27 14.98, Mullhyttan 59.16 14.68, " +
            "Norra Bro 59.22 15.25, Odensbacken 59.16 15.53, Olshammar 58.75 14.80, Pålsboda 59.06 15.34, " +
            "Rockhammar 59.53 15.45, Runnaby 59.30 15.13, Sannahed 59.09 15.15, Sjöboviken 59.32 15.56, " +
            "Sköllersta 59.14 15.34, Stora Mellösa 59.21 15.50, Storå 59.70 15.11, Striberg 59.55 14.93, " +
            "Stråssa 59.74 15.20, Ställdalen 59.94 14.94, Svartå 59.13 14.52, Södra Bro 59.18 15.25, " +
            "Valåsen 59.30 14.57, Vedevåg 59.53 15.29, Vintrosa 59.24 14.92, Vretstorp 59.02 14.87, " +
            "Zinkgruvan 58.81 15.10, Åbytorp 59.13 15.07, Åmmeberg 58.87 15.00, Ås 59.53 14.98, " +
            "Åsbro 58.99 15.06, Ölmbrotorp 59.39 15.24, Östansjö 59.04 14.98",
    "Östergötland" to "Askeby 58.41 15.85, Bankekind 58.37 15.82, Berg 58.22 16.03, Berga 58.60 16.25, " +
            "Bergs slussar 58.49 15.53, Bestorp 58.23 15.73, Björsäter 58.34 16.02, Borensberg 58.56 15.27, " +
            "Borggård 58.73 15.56, Brokind 58.22 15.68, Butbro 58.71 15.84, Djurön 58.63 16.34, " +
            "Eksund 58.59 16.08, Ekängen 58.47 15.64, Falerum 58.15 16.20, Falla 58.68 15.75, " +
            "Fornåsa 58.48 15.23, Fyrby 58.61 16.13, Fågelsta 58.46 15.04, Gistad 58.47 15.89, " +
            "Graversfors 58.69 16.15, Grebo 58.30 15.87, Gryt 58.19 16.82, Grytgöl 58.80 15.57, " +
            "Gusum 58.27 16.50, Herstadberg 58.63 16.18, Hestra 57.96 15.07, Hogstad 58.33 15.03, " +
            "Horn 57.90 15.84, Hällestad 58.73 15.58, Hästholmen 58.28 14.64, Igelfors 58.85 15.70, " +
            "Kartlandet 58.64 16.10, Kimstad 58.55 15.97, Klockrike 58.50 15.34, Krokek 58.67 16.37, " +
            "Kränge 58.44 15.47, Lindö 58.61 16.26, Linghem 58.43 15.79, Ljunga 58.58 16.31, " +
            "Ljungsbro 58.51 15.50, Ljusfallshammar 58.79 15.50, Lotorp 58.74 15.82, Luddingsbo 58.51 16.13, " +
            "Lundby 58.55 16.30, Malm 58.55 16.30, Malmslätt 58.42 15.51, Mantorp 58.35 15.29, " +
            "Marby 58.60 16.29, Marbystrand 58.60 16.29, Maspelösa 58.49 15.42, Mogata 58.45 16.45, " +
            "Norsholm 58.51 15.97, Nykil 58.29 15.45, Nykyrka 58.62 14.97, Rappestad 58.40 15.42, " +
            "Rejmyre 58.83 15.93, Rimforsa 58.14 15.68, Ringarum 58.33 16.45, Ringstadmo 58.64 16.10, " +
            "Rydsnäs 57.80 15.15, Sidus 58.61 16.34, Simonstorp 58.79 16.15, Sjögestad 58.36 15.37, " +
            "Skeda udde 58.29 15.56, Skänninge 58.39 15.09, Skärblacka 58.58 15.91, Slaka 58.36 15.56, " +
            "Snöveltorp 58.50 16.16, Sonstorp 58.72 15.64, Spångsholm 58.35 15.23, Strålsnäs 58.24 15.09, " +
            "Sturefors 58.34 15.72, Svärtinge 58.66 16.02, Sya 58.33 15.23, Södra Freberga 58.51 15.02, " +
            "Tallboda 58.42 15.68, Tjällmo 58.72 15.36, Ulrika 58.13 15.43, Vikingstad 58.38 15.43, " +
            "Vånga 58.58 15.81, Väderstad 58.31 14.93, Västanvik 58.69 14.94, Västerlösa 58.42 15.34, " +
            "Västra Husby 58.48 16.17, Åby 58.66 16.17, Öbonäs 58.54 16.19, Österbymo 57.83 15.28, " +
            "Österstad 58.52 15.18, Östra Husby 58.58 16.56, Östra Ryd 58.40 16.16"
)
