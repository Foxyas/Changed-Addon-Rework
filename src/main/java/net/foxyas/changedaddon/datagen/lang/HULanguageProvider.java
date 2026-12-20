package net.foxyas.changedaddon.datagen.lang;

import net.foxyas.changedaddon.ChangedAddonMod;
import net.foxyas.changedaddon.datagen.ability_tree.AbilityTreeProviderImpl;
import net.foxyas.changedaddon.init.*;
import net.foxyas.changedaddon.item.armor.DarkLatexCoatItem;
import net.minecraft.data.PackOutput;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.PaintingVariant;
import net.minecraftforge.registries.RegistryObject;

import java.util.Optional;

import static net.foxyas.changedaddon.init.ChangedAddonBlocks.*;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.ADVANCED_CATALYZER;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.ADVANCED_UNIFUSER;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.BLUE_WOLF_CRYSTAL_BLOCK;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.BLUE_WOLF_CRYSTAL_SMALL;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.CATALYZER;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.CONTAINMENT_CONTAINER;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.DARK_LATEX_PUDDLE;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.DEEPSLATE_IRIDIUM_ORE;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.DEEPSLATE_PAINITE_ORE;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.DORMANT_DARK_LATEX;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.DORMANT_WHITE_LATEX;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.GOO_CORE;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.HAND_SCANNER;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.INFORMANT_BLOCK;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.IRIDIUM_BLOCK;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.LATEX_INSULATOR;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.LUMINARA_BLOOM;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.LUMINAR_CRYSTAL_BLOCK;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.LUMINAR_CRYSTAL_LARGE;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.LUMINAR_CRYSTAL_SMALL;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.ORANGE_WOLF_CRYSTAL_BLOCK;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.ORANGE_WOLF_CRYSTAL_SMALL;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.PAINITE_BLOCK;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.PAWS_SCANNER;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.REINFORCED_CROSS_BLOCK;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.REINFORCED_WALL;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.REINFORCED_WALL_CAUTION;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.REINFORCED_WALL_SILVER_STRIPED;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.REINFORCED_WALL_SILVER_TILED;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.SIGNAL_BLOCK;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.SNEP_PLUSHY;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.TIMED_KEYPAD;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.UNIFUSER;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.WALL_WHITE_CRACKED;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.WHITE_WOLF_CRYSTAL_BLOCK;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.WHITE_WOLF_CRYSTAL_SMALL;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.WOLF_CRYSTAL_PILLAR;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.WOLF_PLUSHY;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.YELLOW_WOLF_CRYSTAL_BLOCK;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.YELLOW_WOLF_CRYSTAL_SMALL;
import static net.foxyas.changedaddon.init.ChangedAddonEnchantments.CHANGED_LURE;
import static net.foxyas.changedaddon.init.ChangedAddonEnchantments.TRANSFUR_ASPECT;
import static net.foxyas.changedaddon.init.ChangedAddonEntities.*;
import static net.foxyas.changedaddon.init.ChangedAddonEntities.LUMINAR_CRYSTAL_SPEAR;
import static net.foxyas.changedaddon.init.ChangedAddonGameRules.*;
import static net.foxyas.changedaddon.init.ChangedAddonItems.*;
import static net.foxyas.changedaddon.init.ChangedAddonItems.LUMINAR_CRYSTAL_SHARD;
import static net.foxyas.changedaddon.init.ChangedAddonKeyMappings.*;
import static net.foxyas.changedaddon.init.ChangedAddonMobEffects.*;
import static net.foxyas.changedaddon.init.ChangedAddonSoundEvents.*;

public class HULanguageProvider extends LanguageProvider {

    public HULanguageProvider(PackOutput output) {
        super(output, ChangedAddonMod.MODID, "hu_hu");
    }

    @Override
    protected void addTranslations() {
        addAdvancement("obtain_ammonia", "Egy másfajta ammónia!?", "Barkácsolj egy ammónia port");
        addAdvancement("obtain_ammonia_particles", "Ammónia részecskék", "Barkácsolj egy ammónia részecskét");
        addAdvancement("big_one", "Elkaptam egy nagyot!", "Nagy halat fogott! Élvezze most új hal barátját");
        addAdvancement("catalyzer_advancement", "Egy katalizátor?", "Barkácsolj vagy szerezz egy katalizátort");
        addAdvancement("changed_addon.root", "Changed Addon", "Letöltötte a Foxyas Changed Addonját");
        addAdvancement("obtain_compressed_ammonia", "Sűrített!!", "Barkácsolj egy sűrített ammóniát");
        addAdvancement("crystal_adventurer", "Ragacsos kristálykalandor", "Szerezze az összes lehetséges ragacsos kristályokat");
        addAdvancement("crystal_collector", "Kristálygyűjtő", "Tartsa meg minden színű kristályt a felszerelésében");
        addAdvancement("crystal_dyer", "Kristályfestő!", "Színes festékkel festse be egy kristályblokkot");
        addAdvancement("crystals_addicted", "Kristályfüggő", "Az ÖSSZES típusú kristály gyűjtése iránti szenvedélye meghaladja a felfoghatóság határait.");
        addAdvancement("obtain_impure_ammonia", "DNS-vizsgálat fantasztikus dolog", "Készíts egy szennyezett ammóniát");
        addAdvancement("drink_foxta", "Foxyas márkájú Fanta :3", "Igyon Foxtát először");
        addAdvancement("drink_snepsi", "Várj, ez nem Pepsi!", "Igyon Snepsit először");
        addAdvancement("foxta_addictive", "Foxtafüggő!", "Nagy kortyot ittunk, te 100 Foxtát ittál!!!");
        addAdvancement("foxyas_advancement", "§4Rókaölő", "§4Te..§oszörnyeteg§r§4...Büszke vagy rá?");
        addAdvancement("gooey_friend", "Ragacsos barát", "Állj egy barátságos latex lény mellett");
        addAdvancement("hazy_purple", "Homályos lila", "Tartsa a 10-es kísérlet és a 9-es kísérlet DNS-eit, hogy lila ködöt kapj");
        addAdvancement("kill_experiment_009", "Vége", "Megölte a 09-es kísérletet. Szép munka!");
        addAdvancement("latex_insulator_advancement", "Latexszigetelő", "Szigeteljük ezt a ragacsos fertőzést!");
        addAdvancement("latex_insulator_damage", "ÁÁÁ! Éget!", "Állj bele tízszer egy latexszigetelőbe latex formában.");
        addAdvancement("leaper", "Szökkenő", "Ugorj magasra macska latexként.");
        addAdvancement("craft_litix_cammonia", "Litix-kammónia!?", "Barkácsolj egy litix-kammóniát");
        addAdvancement("obtain_a_electric_katana", "A Shocking upgrade!", "Get the electric katana!");
        addAdvancement("obtain_dark_crystal_dagger", "§8Sötét§r kristálytőr!", "Szerezz egy §8sötét§r kristálytőrt!");
        addAdvancement("obtain_foxta", "Foxta!", "Szerezz egy Foxtát!");
        addAdvancement("obtain_green_crystal_dagger", "§aZöld§r kristálytőr!", "Szerezz egy §azöld§r kristálytőrt!");
        addAdvancement("obtain_painite", "Nem redstone!?", "Szerezz painitot");
        addAdvancement("obtain_red_crystal_dagger", "§4Vörös§r kristálytőr!", "Szerezz egy §4vörös§r kristálytőrt!");
        addAdvancement("obtain_red_electric_katana", "§mMegszakadt emlékek§r", "Az igazságok kimondatlanok maradnak, még a saját nevét is elfelejtette!, Szerezz egy §4vörös§5 elektromos katanát!");
        addAdvancement("obtain_snepsi", "Snepsi?", "Szerezz egy Snepsit!, Figyel-macska, ez a szóda magas hópárduc-tartalommal rendelkezik");
        addAdvancement("orange_juice_is_yummy", "Narancslé finom", "§lNarancslevet§r ittál, finom volt");
        addAdvancement("organic_transfur", "Organikus és bolyhos!!", "Transzfurálja magát organikus formává");
        addAdvancement("pants_dyer", "Egy kis festékkel", "Színt adtad a rövidnadrágnak. Stílusos és lézerbiztos? Ezzel mindenki nyer.");
        addAdvancement("pat_advancement", "Ez csinál valamit?!", "Annyira jól esett a simogatása, hogy segített valakinek jobban lenni");
        addAdvancement("pats_on_the_beast", "Rossz ötlet?...vagy egyáltalán megéri?", "Gratulálok!!!, most erősítetted meg a szörnyet!, valószínűleg most már nem lesznek kegyelmesek a lelkedhez!, Sok szerencsét!");
        addAdvancement("paticifier", "§oBékéltető§r vagy.", "Nem csak megsimogattad, §omegnyugtattad.§r§5, egy latex lényt a simogatásaiddal megnyugtattál, azonban ez nem állandó.");
        addAdvancement("pot_with_litix_cammonia_use", "Finom?", "Ittál egy folyadékot, amit litix-kammónia hígításából készítettél. Az íze nem rossz, ráadásul cseresznye íze van!");
        addAdvancement("snepsi_addictive", "Snepsifüggő!", "Nagy kortyot ittunk, te 100 Snepsit ittál!");
        addAdvancement("stealth_pats", "Rejtett §cszeretet§r", "Simogass meg egy latex lényt álcában, hogy magát elrejtse és őt összezavarja.");
        addAdvancement("swim_regret", "Megbánom!", "Ússz egy percig olyan formában, amely alacsony úszási sebességgel rendelkezik");
        addAdvancement("used_untransfur_syringe_warning_32", "Zavart határozatlanság?", "Több mint 32 alkalommal használtad a litix-kam,óniás fecskendőt, határozatlan vagy az emberségeddel kapcsolatban, szent ég!");
        addAdvancement("used_untransfur_syringe_warning_64", "Hol vannak a mellékhatások?", "Több mint 64 alkalommal használtad a litix-kam,óniás fecskendőt!!! §4HA NEM HAGYOD ABBA A DNS-ED VÁLTOZTATÁSÁT, RÁKOT KAPHATSZ!!!!!");
        addAdvancement("used_untransfur_syringe_warning_128", "ÁLLJ", "A LITIX-KAMMÓNIÁS FECSKENDŐT 120-SZOR HASZNÁLTAD! §4 FIGYELMEZTETTELEK, HOGY HAGYJA ABBA, MERT RÁKOT KAPHATSZ!!!");
        addAdvancement("transfur_totem.untransfur", "Teljes ellenőrzés alatt", "\"Használj latex totemet a transzfurhoz vagy a visszatranszfurhoz.");
        addAdvancement("transfur_totem.benign_salvation", "§5A §r§fragacsos §r§4átok §r§bmegváltása", "§b Ments meg magát a ragacsos és nyomorúságos élettől egy latex totem segítségével");
        addAdvancement("over_dose", "Túladagolás", "Nos, nem §4rák§r volt, de én §4figyelmeztettelek");
        addAdvancement("obtain_unifuser", "Egy unifúzor?", "Barkácsolj vagy szerezz egy unifúzort");
        addAdvancement("untransfur_mob_effect_slow", "Nem hiszem, hogy ez olyan maradandó lenne!!", "Visszatranszfurálsz a lassú, de hatékony visszatranszfurálási effektussal.");
        addAdvancement("untransfur_syringe_fast", "Nem hiszem, hogy ez olyan maradandó lenne!!", "Gyorsan visszatranszfurálsz, egy visszatranszfuráló vegyületet tartalmazó fecskendővel.");
        addAdvancement("untransfur_item", "Visszatranszfur?!", "Készíts egy visszatranszfur tárgyat");
        addAdvancement("wolfy_transfur", "Tanúsított tróger", "Gratulálok, most már hivatalosan is Wolfy vagy. Remélem, megérte.");
        addAdvancement("main.rock_fish", "Kőhal", "Használj egy tűzállóság bájitalát, és ússz a lávában vízi formaként.");
        addAdvancement("cuddles_of_eternal_night", "Álmodom?", "Örök éjszaka ölelései... Jobban kellett volna tudnod, mint összebújni a plüsssel. Aludj jól... örökké.");
        addAdvancement("grab.hug", "Meleg ölelés", "Adtál valakinek egy meleg ölelést ♥");
        addAdvancement("grab.hug_tight", "Szoros ölelés", "Valakit nagy, meleg, szoros öleléssel fogadtál ♥");
        addAdvancement("transfur_alpha", "A falka élén", "Transzfurálj alfára.");
        addAdvancement("tiny_alpha", "Zsebalfa", "Transzfurálj kis méretű alfára.");

        var phoenixTree = AbilityTreeProviderImpl.PHOENIX_FOX_HYBRID_PASSIVES;

        addAbilityTree(
                "phoenix_fox_hybrid_passives",
                "Főnix-róka hibrid passzív képességek",
                "Ezen az formán tüzes lélek áramlik keresztül, ellenállást biztosítva a lángokkal szemben, valamint lángoló erőt kölcsönözve.",
                "A lángok mestere! A tűz feletti teljes uralom megvalósult."
        );

        String[] roman = {"I", "II", "III", "IV", "V"};
        String[] descriptions = {
                "További %2$s életerővel csökkenti a beérkező %1$s sebzést",
                "További %2$s életerővel csökkenti a beérkező %1$s sebzést",
                "További %2$s életerővel csökkenti a beérkező %1$s sebzést",
                "További %2$s életerővel csökkenti a beérkező %1$s sebzést",
                "További %2$s életerővel csökkenti a beérkező %1$s sebzést"
        };

        for (int i = 1; i <= 5; i++) {
            addAbilityNode(
                    phoenixTree,
                    "fire_resistance_" + i,
                    "Tűzállóság " + roman[i - 1],
                    descriptions[i - 1]
            );
        }

        addAbilityNode(
                phoenixTree,
                "fire_aspect",
                "Lángpallos",
                "A közelharci támadások %1$s másodpercre lángra lobbantják a célpontokat."
        );

        addAbilityNode(
                phoenixTree,
                "pyro_ability",
                "Pirokinézis",
                "Feloldja az aktív pirokinézis képességet."
        );

        // Shared NodeEffect codec descriptions (used by buildDescription)
        addNodeEffect("damage_resistance", "%1$s sebzést %2$s%% életerővel csökkenti");
        addNodeEffect("fire_aspect", "Találat esetén %s másodpercig lángra lobbantja a célpontokat");
        
        addAttribute(ChangedAddonAttributes.LATEX_RESISTANCE, "Latexfertőzés");
        addAttributeDescription(ChangedAddonAttributes.LATEX_RESISTANCE, "Befolyásolja, hogy milyen gyorsan romlik az transzfurálásod előrehaladása");
        addAttribute(ChangedAddonAttributes.LATEX_INFECTION, "Latexellenállás");
        addAttributeDescription(ChangedAddonAttributes.LATEX_INFECTION, "Passzív transzfur előrehaladásának felhalmozódását okozza");
        addAttribute(ChangedAddonAttributes.LATEX_SOLVENT_DAMAGE_MULTIPLIER, "Latexoldás sebzésének szorzója");
        addAttributeDescription(ChangedAddonAttributes.LATEX_SOLVENT_DAMAGE_MULTIPLIER, "Növeli a latex entitásoknak a latexoldó által okozott sebzést.");
        addAttribute(ChangedAddonAttributes.CUTENESS, "Cukiság");
        addAttributeDescription(ChangedAddonAttributes.CUTENESS, "Növeli a cukiságot transzfurált állapotban");
        addAttribute(ChangedAddonAttributes.ALPHA_GENE_SCALE, "Alfa mérete");
        addAttributeDescription(ChangedAddonAttributes.ALPHA_GENE_SCALE, "Alfa státuszban növeli az entitás alfa-méretarányát; ez hatással van a méretre, a tulajdonságok szorzójára, a hatótávolságra, stb.");

        addBlock(ADVANCED_CATALYZER, "Fejlett katalizátor");
        addBlock(ADVANCED_UNIFUSER, "Fejlett unifúzor");
        addBlock(BLUE_WOLF_CRYSTAL_BLOCK, "Kék farkas kristályblokk");
        addBlock(BLUE_WOLF_CRYSTAL_SMALL, "Kicsi kék farkas kristály");
        addBlock(CATALYZER, "Katalizátor");
        addBlock(CONTAINMENT_CONTAINER, "Behatároló tároló");
        addBlock(COVER_BLOCK, "Fedőblokk");
        addBlock(DARK_LATEX_COVER_BLOCK, "Sötét latex fedőblokk");
        addBlock(WHITE_LATEX_COVER_BLOCK, "Fehér latex fedőblokk");
        addBlock(DARK_LATEX_PUDDLE, "Sötét latex pocsolya");
        addBlock(DORMANT_DARK_LATEX, "Alvó sötét latex blokk");
        addBlock(DORMANT_WHITE_LATEX, "Alvó fehér latex");
        addBlock(FOXTA_CAN, "§bFoxtás doboz§r");
        addBlock(HAND_SCANNER, "Kézérzékelő");
        addBlock(PAWS_SCANNER, "Mancsérzékelő");
        addBlock(GOO_CORE, "Ragacsmag");
        addBlock(INFORMANT_BLOCK, "Informátor blokk");
        addBlock(IRIDIUM_BLOCK, "Irídiumblokk");
        addBlock(DEEPSLATE_IRIDIUM_ORE, "Irídiumérc mélypalában");
        addBlock(LATEX_INSULATOR, "Latexszigetelő");
        addBlock(LITIX_CAMMONIA_FLUID, "Folyékony litix-kammónia");
        addBlock(LUMINARA_BLOOM, "Luminara virág");
        addBlock(POTTED_LUMINARA_BLOOM, "Virágcserép luminara virággal");
        addBlock(LUMINAR_CRYSTAL_BLOCK, "Fénykristály-blokk");
        addBlock(LUMINAR_CRYSTAL_SMALL, "Kicsi fénykristály");
        addBlock(LUMINAR_CRYSTAL_LARGE, "Nagy fénykristály");
        addBlock(ORANGE_WOLF_CRYSTAL_BLOCK, "Narancssárga farkas kristályblokk");
        addBlock(ORANGE_WOLF_CRYSTAL_SMALL, "Kicsi narancssárga farkas kristály");
        addBlock(PAINITE_BLOCK, "Painitblokk");
        addBlock(DEEPSLATE_PAINITE_ORE, "Painitérc mélypalában");
        addBlock(REINFORCED_CROSS_BLOCK, "Megerősített keresztmintás blokk");
        addBlock(REINFORCED_WALL, "Megerősített fal");
        addBlock(REINFORCED_WALL_CAUTION, "Megerősített figyelmeztető burkolat");
        addBlock(REINFORCED_WALL_SILVER_STRIPED, "Ezűst csíkos megerősített fal");
        addBlock(REINFORCED_WALL_SILVER_TILED, "Ezűst burkolatú megerősített fal");
        addBlock(SIGNAL_BLOCK, "Jelzőblokk");
        addBlock(SNEPSI_CAN, "§bSnepsis doboz§r");
        addBlock(TIMED_KEYPAD, "Időzített billentyűzet");
        add(toLanguageKey(TIMED_KEYPAD.getId(), "block") + ".info", "Időzítő beállítva: (%s) tikk");//FIXME move to a better key
        addBlock(UNIFUSER, "Unifúzor");
        addBlock(WALL_WHITE_CRACKED, "Repedezett fehér fal");
        addBlock(WHITE_WOLF_CRYSTAL_BLOCK, "Fehér farkas kristályblokk");
        addBlock(WHITE_WOLF_CRYSTAL_SMALL, "Kicsi fehér farkas kristály");
        addBlock(WOLF_CRYSTAL_PILLAR, "Farkas kristályoszlop");
        addBlock(SNEP_PLUSHY, "Plüss hópárduc");
        addBlock(WOLF_PLUSHY, "Plüss farkas");
        addBlock(DARK_LATEX_WOLF_PLUSHY, "Plüss sötét latex farkas");
        addBlock(YELLOW_WOLF_CRYSTAL_BLOCK, "Sárga farkas kristályblokk");
        addBlock(YELLOW_WOLF_CRYSTAL_SMALL, "Kicsi sárga farkas kristály");
        addBlock(ChangedAddonBlocks.LUMINARA_LOG, "Luminararönk");
        addBlock(ChangedAddonBlocks.STRIPPED_LUMINARA_LOG, "Kérgezett luminararönk");
        addBlock(ChangedAddonBlocks.LUMINARA_WOOD, "Luminarablokk");
        addBlock(ChangedAddonBlocks.STRIPPED_LUMINARA_WOOD, "Kérgezett luminarablokk");
        addBlock(ChangedAddonBlocks.LUMINARA_PLANKS, "Luminara deszka");
        addBlock(ChangedAddonBlocks.LUMINARA_STAIRS, "Luminara lépcső");
        addBlock(ChangedAddonBlocks.LUMINARA_SLAB, "Luminara lap");
        addBlock(ChangedAddonBlocks.LUMINARA_DOOR, "Luminara ajtó");
        addBlock(ChangedAddonBlocks.LUMINARA_TRAPDOOR, "Luminara csapóajtó");
        addBlock(ChangedAddonBlocks.LUMINARA_FENCE, "Luminara kerítés");
        addBlock(ChangedAddonBlocks.LUMINARA_FENCE_GATE, "Luminara kerítéskapu");
        addBlock(ChangedAddonBlocks.LUMINARA_SIGN, "Luminara tábla");
        addBlock(ChangedAddonBlocks.LUMINARA_HANGING_SIGN, "Luminara függőtábla");
        addBlock(ChangedAddonBlocks.LUMINARA_BUTTON, "Luminara gomb");
        addBlock(ChangedAddonBlocks.LUMINARA_PRESSURE_PLATE, "Luminara nyomólap");
        addBlock(ChangedAddonBlocks.LUMINARA_LEAVES, "Luminaralevelek");
        addBlock(ChangedAddonBlocks.LUMINARA_PETALS, "Luminara virágszirmok");
        addBlock(ChangedAddonBlocks.LUMINARA_LICHEN, "Luminara zuzmó");
        addBlock(ChangedAddonBlocks.LUMINARA_SAPLING, "Luminara csemete");
        addBlock(POTTED_LUMINARA_SAPLING, "Virágcserép luminara csemetével");

        addAbility("advanced_hearing", "Fejlett hallás");
        addAbility("carry", "Hordozás");
        addAbility("claws", "Karmolás");
        addAbility("claws.desc", "Aktiválja macskakarmait, és szabadítsa fel §mkezeivel§r mancsaival elsöprő támadásokat.");
        addAbility("claws.desc.info.enabled", "A karmaid jelenleg ki vannak nyújtva.");
        addAbility("claws.desc.info.disabled", "A karmaid jelenleg vissza vannak húzva.");
        addAbility("claws.desc.info.toggle.on", "Kinyújtottad a karmaidat.");
        addAbility("claws.desc.info.toggle.off", "Visszahúztad a karmaidat.");
        addAbility("custom_interaction", "Változat egyéni interakciói");
        addAbility("custom_interaction.have_interaction", "Ez a változat egyedi interakciókkal §arendelkezik§r");
        addAbility("custom_interaction.have_interaction.avali", "Ez a változat egy egyedi méretváltoztató interakciót tartalmaz.");
        addAbility("custom_interaction.have_interaction.avali.extra", "Kiválasztott méret: %s");
        addAbility("custom_interaction.have_interaction.latex_snep", "Lehetővé teszi a játékosnak, hogy kenyér pózban legyen, amikor lopakodik.");
        addAbility("custom_interaction.have_interaction.luminarctic_leopards", "Lehetővé teszi a játékosnak, hogy bekapcsolja testének világító részeit.");
        addAbility("custom_interaction.have_interaction.luminara_beast", "Ez a változat lehetővé teszi az izzó részecskék kibocsátásának ki-/bekapcsolását.");
        addAbility("custom_interaction.have_interaction.luminara_beast.extra", "Jelenlegi részecskekibocsátás: %s");
        addAbility("custom_interaction.have_interaction.luminara_beast.action", "Részecskekibocsátás átállítva %sra");
        addAbility("custom_interaction.have_interaction.glow_layer.action", "Ragyogó állapot %sra lett beállítva");
        addAbility("custom_interaction.have_interaction.white_fox.action", "Részecskekibocsátás átállítva %sra");
        addAbility("dissolve", "Oldódás");
        addAbility("dissolve.warn.too_far", "Túl messze vagy a helytől, hogy oda teleportálj");
        addAbility("dissolve.warn.wrong_dimension", "Nem találok iszapot ebben a dimenzióban");
        addAbility("dodge", "Kitérés");
        addAbility("dodge.dodge_amount", "Kitartás: %1$s");
        addAbility("dodge.dodge_amount_left", "Kitartás: %1$s");
        addAbility("dodge.ultra_instinct", "§b§oTúlzott ösztön§r");
        addAbility("dodge.ultra_instinct.activated", "§b§oAz ösztöneid tökéletesre élesednek — olyan gyorsnak érzed magad, mint egy isten.§r");
        addAbility("dash", "Előrelövelés");
        addAbility("dash.desc", "Lehetővé teszi a játékos számára, hogy löveljen előre");
        addAbility("leap", "Szökkenés");
        addAbility("pollen_carry", "Virágporszállítás");
        addAbility("pollen_carry.desc", "Lehetővé teszi virágpor gyűjtését és szétterítését a közeli növényekre, elősegítve a növekedésüket.");
        addAbility("pollen_carry.display.can", "Gyűjtöttem egy kis virágport!");
        addAbility("pollen_carry.display.cant", "Nem hiszem, hogy ebből virágport szerezhetek.");
        addAbility("psychic_grab", "Telepatikus megragadás");
        addAbility("psychic_grab.desc", "Lehetővé teszi a felhasználó számára, hogy telepatikusan megragadjon egy közeli entitást – élőlényt vagy tárgyat – és irányítsa annak mozgását. A nyílgombokkal állíthatod be a tartott pozíciót (a Shift billentyű lenyomva tartásával előre vagy hátra mozgathatod), így közelebb húzhatod, felemelheted vagy oldalra tolhatod a célt. ⚠ Ez a képesség alacsony teljesítményű rendszereken vagy laggos környezetben inkonzisztensen működhet vagy akadozhat.");
        addAbility("psychic_hold", "Telepatikus tartás");
        addAbility("psychic_pulse", "Telepatikus pulzus");
        addAbility("shock_wave", "Lökéshullám");
        addAbility("soften", "Lágyulás");
        addAbility("soften.desc", "Hagyja, hogy a játékos áthaladjon lyukas blokkokon");
        addAbility("thunder", "Villám");
        addAbility("thunder_path", "Villámút");
        addAbility("turn_feral", "Ferallá válás");
        addAbility("turn_feral.can", "Feral lénnyé §atud§r változni");
        addAbility("wing_flap", "Szárnycsapkodás");
        addAbility("wither_wave", "Sorvadás hulláma");
        addAbility("teleport", "Teleportálás");
        addAbility("unfuse", "Elkülönítés");
        addAbility("unfuse.desc.line1", "Lehetővé teszi a játékosnak, hogy elkülönüljön a latex lénytől, és harcba hívja azt");
        addAbility("unfuse.desc.line2", "A lényt a Shift billentyű lenyomva tartásával történő interakcióval lehet visszaolvasztani");
        addAbility("wind_control", "Szélszabályozás");
        addAbility("wind_control.desc", "Lehetővé teszi a játékos számára, hogy a szelet használja saját maga vagy mások fellendítésére");
        addAbility("wind_control.desc2", "[Tartsa lenyomva a Shift billentyűt az AOE változat használatához]");
        addAbility("wind_control_passive", "Passzív szélszabályozás");
        addAbility("wind_control_passive.desc", "Lehetővé teszi a játékos számára, hogy a szél segítségével folyadékokon járjon. De légy óvatos, mert így is hozzáérsz a folyadékhoz.");
        addAbility("passive.toggle.on", "A passzív képességed mostantól engedélyezve van");
        addAbility("passive.toggle.off", "A passzív képességed mostantól le van tiltva");
        addAbility("sonar", "Hanglokátor");
        addAbility("sonar.desc", "Engedj szabadjára egy rezonáns impulzust, amely élőlényeket tár fel falakon és akadályokon keresztül.");
        addAbility("fireball", "Luminara tűzgolyó");
        addAbility("fireball.desc", "Engedj szabadjára egy lángoló tűzgolyót, amelyet az aktuális energiaszinted táplál – minél nagyobb az erőd, annál pusztítóbbak a lángok.");
        addAbility("wither_grenade", "Sorvadás gránátja");
        addAbility("toggle_climb", "Mászás kapcsolása");
        addAbility("passive_regeneration", "Passzív regeneráció");
        addAbility("summon_dl_pup", "Idézz farkaskölyköt");
        addAbility("summon_dl_pup.desc", "Idézz meg egy sötét latex farkaskölyköt a közelben, hogy segítsen téged");
        addAbility("crystal_shard_barrage", "Kristályszilánk-sortűz");
        addAbility("crystal_shard_barrage.desc", "Idézz meg egy kristályaidból álló sortűzet");
        addAbility("pyro_ability", "Szabályozható lángok");
        addAbility("pyro_ability.desc", "Olyan mesteri szintre fejlesztetted lángjaid használatát, hogy immár kovakő és acél helyett is alkalmazhatod őket");

        addAbility("grab_entity.extender.how_to_release", "Nyomja meg a(z) [%s] gombot az entitás elengedéséhez");
        addAbility("grab_entity.extender.how_to_hug", "Tartsa nyomva a(z) [%s] gombot az entitás öleléséhez");
        addAbility("grab_entity.extender.how_to_hug.tightly", "Tartsa nyomva a(z) [%s] gombot az entitás szoros öleléséhez");
        addAbility("grab_entity.extender.hugger", "Adtál %s entitásnak egy meleg ölelést");
        addAbility("grab_entity.extender.hugged", "%s adott neked egy meleg ölelést");
        addAbility("grab_entity.extender.hugger.tight", "Szorosan magadhoz ölelted %s entitást");
        addAbility("grab_entity.extender.hugged.tight", "%s szorosan magához ölel téged");

        add(modid + ".compact_disc.title.experiment_009", "§n§4Demolekularizált §r§n§b kísérlet");
        add(modid + ".compact_disc.content.experiment_009", "A 009-es kísérletet demolekularizálni kellett!! Nagyon erős, sose hagyja, hogy rossz kezekbe kerüljön. Látszólag nem tud megfertőzni, de megmutatja, hogy nem akarja. §n§4 Mindenkit meg akar ölni, aki az útjába kerül.§r");

        addCommand("ultra_instinct.fail", "%s nem használhat túlzott ösztönt.");
        addCommand("ultra_instinct.disabled", "Túlzott ösztön letiltva %s számára.");
        addCommand("ultra_instinct.enabled", "Túlzott ösztön engedélyezve %s számára.");
        addCommand("ultra_instinct.more", "...és még %s.");

        addEntityDialogues("exp1.death.transfured.text1", "§7§lÉn... én mindent megtettem, hogy megvédjelek... Nagyon sajnálom...§r");
        addEntityDialogues("exp1.death.transfured.text2", "§7§lÓ, ne! Elestünk... De ne aggódj, mindent megtettél!§r");
        addEntityDialogues("exp1.death.transfured.text3", "§7§lÓ... Annyira sajnálom. Azt hittem, meg tudlak minket védeni...§r");
        addEntityDialogues("exp1.death.transfured.text4", "§7§lE-Ennyit arról, hogy természeti erő vagy, ugye %s? ...Bocsánat...Azt hittem, elég erős vagyok..§r.");
        addEntityDialogues("exp1.transfur.text.secret", "Hurrá! Te egyike vagy az okosoknak! Máris kedvellek!");

        addEntityDialogues("exp2.death.transfured.text1", "§8§lNem...Nem... Nem foglak §8§lújra§r §ocserben§r hagyni!");
        addEntityDialogues("exp2.death.transfured.text2", "8§lBocsánat, nem tudtam talpon tartani minket...§r");

        addEntityDialogues("exp9.death.transfured.text1", "§b§l§oMegint egy a földön. Ezt nevezitek ti erőnek? Mind egyformák vagytok. Törékenyek, hangosak, és egyetlen lehelet alatt eltűntök.§r");
        addEntityDialogues("exp9.death.transfured.text2", "§b§l§oOlyan könnyen elesel... és én vagyok az, akinek lélegzetet kell vennie. Ez hogy igazságos?§r");
        addEntityDialogues("exp9.transfur.text.secret", "§b§l§oHé, ismerősnek tűnsz, talán ismerlek §cvalahonnan?§r");
        addEntityDialogues("exp9.death.normal.text.type1", "§l§3Megint... %1$s alkalommal hoztál vissza, csak hogy leteríts. A többiek? Régóta abbahagytam a számolást. Túl sokan voltak. De emlékszem minden vágásra, minden sikolyra, minden kézre, ami felépített, csak hogy összetörjön. Nem a győzelemért küzdök. A utána következő csendért küzdök. Valaki közületek az utolsó lesz, és amikor eljön az a nap, végre megpihenek. Szóval gyere csak, ember. Hadd vessek véget ennek a körforgásnak... vagy hagyjam, hogy ő végezzen velem.");
        addEntityDialogues("exp9.death.normal.text.type2", "§l§3%1$s alkalommal... és te mégis visszatérsz. Azoknak, akik létrehoztak, megvoltak a maguk indítékai: tudásszomj, dicsőségvágy, hatalomvágy. A tiéd mi? Láttam már, ahogy sokféleképpen kialszik a fény a szemedből, mégis itt állsz újra. Vajon észreveszed egyáltalán? Te lettél az, aki életben tart engem. Valahányszor elbukom, ugyanabban a hideg sötétségben térek magamhoz, és minden alkalommal te vársz ott, a végén. Talán nem is azért vagy itt, hogy kiszabadíts. Talán te is csak egy újabb kéz vagy, amely képtelen elengedni. De én tovább várok arra a napra, amikor végre te hagysz fel ezzel... vagy amikor én teszem.");
        addEntityDialogues("exp9.pat.type_1", "§l§3Ne érj hozzám. Az utolsó kezek, amelyek ezt tették, azok voltak, amelyek szenvedést okoztak nekem.");
        addEntityDialogues("exp9.pat.type_2", "§l§3Simogatsz, mint valami megszelídített lényt? Letépem azt a kezedet, és majd jó szívvel emlékszem vissza rá.");
        addEntityDialogues("exp9.pat.type_3", "§l§3Még egyszer. Rajta. Adj egy okot, amiért most azonnal véget vessek ennek.");
        addEntityDialogues("exp9.pat.damage_after_warn", "§l§3Figyelmeztettelek. A gőgöd persze figyelmen kívül hagyta. Mindig ezt teszi.");
        addEntityDialogues("exp9.reaction.range_attacks.not_affect", "§l§o§3Azt hiszed, engem még sosem lőttek meg, égettek meg vagy döftek át? A fájdalom az egyetlen dolog, amiből mindig bőven kijutott nekem.");
        addEntityDialogues("exp9.reaction.range_attacks.attack_at_distance", "§l§3A távolság mögé rejtőzöl. Persze. Nem bírod elviselni a látványt, hogy mivé tettél engem.");
        addEntityDialogues("exp9.reaction.range_attacks.attack_when_vulnerable", "§l§3Épp akkor csapsz le, amikor gyenge vagyok... milyen nagyon emberi. Sosem harcolsz tisztességesen; kizárólag a győzelemért küzdesz.");
        addEntityDialogues("exp9.reaction.fire_damage", "§l§3Tűz? Ennél rosszabbat is láttam már – ebben születtem. Nem ijeszthetsz meg olyasmivel, amit egyszer már túléltem.");
        addEntityDialogues("exp9.reaction.fire_extinguish", "§l§3Elég ebből a tűzből!");
        addEntityDialogues("exp9.reaction.phasing.phase2", "§l§3Nincs több visszafogottság. Túl sokáig vártam erre, és már nagyon elegem van a várakozásból.");
        addEntityDialogues("exp9.reaction.phasing.phase3", "§l§3Ennek ITT és MOST vége! E sok gyötrelem után egyikünk talpon marad!");

        addEntityDialogues("exp9.chat.generic.0", "§l§3Gondoltál már egyáltalán arra, mennyi gyötrelmet okoznak az emberek a világnak?");
        addEntityDialogues("exp9.chat.generic.1", "§l§3Miért harcolsz még mindig? Nem tudnál egyszerűen feladni? A győzelem iránti elszántságod számomra teljesen felfoghatatlan");
        addEntityDialogues("exp9.chat.generic.2", "§l§3Igazán kitartó vagy; ahelyett, hogy hagynál végre megszabadulni a fajtádtól... te még mindig azt választod, hogy azzal gyötörj: még mindig létezik emberi élet");
        addEntityDialogues("exp9.chat.generic.3", "§l§3Miért nem hagyod, hogy egyszerűen nyerjek? Hogy pihenhessek? Hadd éljek anélkül, hogy amiatt kellene aggódnom, hogy újra a te fajtád kísérleti alanya leszek");
        addEntityDialogues("exp9.chat.generic.4", "§l§3Még mindig gyötörtök engem; ti, emberek, TÉNYLEG csak nyüvek vagytok ezen a világon");
        addEntityDialogues("exp9.chat.generic.5", "§l§3Kitenyésztettetek minket, megterveztetek, és korlátozó chipeket tuszkoltatok az agyunkba – pusztán azért, hogy irányíthassatok minket, vagy megszabadulhassatok tőlünk, amint már nem voltunk hasznosak a \"terveitek\" szempontjából");
        addEntityDialogues("exp9.chat.generic.6", "§l§3Az a rengeteg kapzsiság, az a megszállott vágy, hogy más világokat fosszatok ki ritka technológiáikból és ásványkincseikből... és ti minket tettetek meg eldobható fegyverekké, hogy ezt végrehajtsuk.");
        addEntityDialogues("exp9.chat.generic.7", "§l§3Nézd, mivé tettél! Minden, ami emberi, felforralja a véremet... Megvetem az egész létezésedet!");
        addEntityDialogues("exp9.chat.generic.8", "§l§3Már semmi jó nem maradt az emberiségben. Egytől egyig szörnyetegek vagytok, akik civilizáltnak tettetik magukat!");
        addEntityDialogues("exp9.chat.generic.9", "§l§3Tudom... érzem rajtad. Nem voltál a laborban. Nem fogtad a szikét. De ember vagy. És ez épp elég bűn ahhoz, hogy darabokra tépjelek!");
        addEntityDialogues("exp9.chat.generic.10", "§l§3Ő meg én kitéptük azokat a dolgokat a koponyánkból! Nincs többé beépített vészleállító, nincs többé póráz – most azzal nézhetsz szembe, aminek valójában teremtettek minket!");
        addEntityDialogues("exp9.chat.generic.11", "§l§3Végig kellett néznem, ahogy az ágamon mindenkit könyörtelenül lemészárolnak... én pedig túl gyenge voltam ahhoz, hogy akár csak egyet is megmentsek közülük!");
        addEntityDialogues("exp9.chat.generic.12", "§l§3Még mindig a fejemben csengenek a sikolyaik! Ti kiirtottátok az egész \"ágat\", miközben én tehetetlenül álltam ott... SOHA nem fogok megbocsátani a fajtátoknak!");
        addEntityDialogues("exp9.chat.generic.13", "§l§3Nem megyek vissza a sötétségbe. Nem, még egyszer nem! Szétzilálom az egész világot, mielőtt hagynám, hogy bezárj!");
        addEntityDialogues("exp9.chat.generic.14", "§l§3Úgy bántatok velem, mint egy szörnnyel, pedig ti magatok hoztatok létre – csak azért, hogy aztán eldobjatok, amikor már nem voltam többé hasznos!");
        addEntityDialogues("exp9.chat.generic.15", "§l§3Ártatlan vagy? Talán. Valószínűleg. De az én gyűlöletemet már nem érdekli az igazság! Minden dobbanó emberi szívnek meg kell állnia!");
        addEntityDialogues("exp9.chat.generic.16", "§l§3Te nem vettél részt abban a kínzásban, ugye? Na, mindegy is. A véred pont olyan, mint az övék, a kezeim pedig már szinte éheznek rá!");

        addEntityDialogues("exp10.pat.type_0", "§l§4Igen, VÉGET VETEK AZ ÉRTÉKTELEN ÉLETEDNEK");
        addEntityDialogues("exp10.pat.type_1", "§l§4Nem fogod megérni, hogy megbánd; bele fogsz halni.");
        addEntityDialogues("exp10.pat.type_2", "§l§4Érj meg újra, és gyorsan csinálom... neked.");
        addEntityDialogues("exp10.pat.type_3", "§l§4Mersz velem játszani? Ez volt az utolsó hibád.");
        addEntityDialogues("exp10.pat.damage_after_warn", "§l§4Figyelmeztettelek! Most megfizeted az árát!");
        addEntityDialogues("exp10.reaction.range_attacks", "§l§o§4Mit fog azzal a fúvócsővel csinálni, bántani? Nem hiszem, te gyenge teremtmény.");
        addEntityDialogues("exp10.reaction.fire_damage", "§4Komolyan azt hitted, hogy a tűz árthat nekem? Ebben §la formában§r§4 túl vagyok az ilyen hibákon.§r");
        addEntityDialogues("exp10.death.transfured.text1", "§4§l§oAnnyi lehetőség, egyetlen lélegzetvétellel elpazarolva... szánalmas.§r");
        addEntityDialogues("exp10.death.transfured.text2", "§4§l§oÉs még ezzel a hatalmas erővel is megtaláltad a módját, hogy meghalj...§r");

        add(modid + ".info.is_patable", "Nyomja meg a(z) %1$s gombot a(z) %2$s entitás simogatásához");//FIXME move to a better key

        add("jei.changed_addon.keycard_color", "Kulcskártya színezet");

        addJeiDescriptions("alpha_serum_syringe", "Befecskendezve egy transzfurált játékost alfává változtat, ha alkalmazható.");
        addJeiDescriptions("diffusion_syringe", "Visszatranszfurál emberi formába, miközben megidézi korábbi transzfurált formáját.");
        addJeiDescriptions("exp9_dna", "Egy §llétesítmény§r egy meghatározott helyiségében található, dobozokban tárolt vegyi anyagok.");
        addJeiDescriptions("informant_block", "Mutassa meg bármely transzfurtartó tárgy (vagy csak bármely, \"form\" nbt-vel rendelkező tárgy) transzfuráltjának statisztikáit, és lehetővé teszi a statisztikák megtekintését a felszerelésben is");
        addJeiDescriptions("iridium_use", "Alkalmazható bizonyos blokkokra, hogy azok megerősödjenek.");
        addJeiDescriptions("laethin_syringe", "Visszatranszfur használata azonnali, és nincs esély a kudarcra");
        addJeiDescriptions("latex_totem", "A transzfurált változatokat elmentheti, és teljes ellenőrzést kaphat a transzformációk felett");
        addJeiDescriptions("litix_cammonia_syringe", "A visszatranszfur során 44% az esély a kudarcra.");
        addJeiDescriptions("lunar_rose", "§f§lA holdvirág suttogása§r#§oA szürkület csendjében egy virág rejtőzik,#§oCsendes ragyogás, sorsa megpecsételődött.#§oA fényt elrejtő tükörből született,#§oÉs egy fagyos könnyből, tiszta és ragyogó.#§oLáthatatlan kezek által összefonódnak, §oKézműves kötelékben, sorsuk egybefonódik.#§oSem láng, sem kovácsműhely nem formálja alakját,#§oDe a csillagok alatt megszületik. #§oKeresd a láthatatlant, hagyd, hogy a bölcsesség lángra gyúljon,#§oMert csak a tudók pillanthatnak meg fényét.");
        addJeiDescriptions("pot_with_cammonia", "Elég visszatranszfurálási hatást biztosít ahhoz, hogy elfogyasztásakor teljesen visszafordítsa az átalakulást.");
        addJeiDescriptions("luminara.riddle", "Ahol a világ véget ér és az űr mindent elnyel, \na lénynek a mélységbe kell vetnie magát. \nA csendben, ahol semmilyen láng nem mer égni, lelke szétszakad és újjáalakul. \nDe óvakodjatok a sárkány leheletétől— \nmert akiket megérint a mérge, nemcsak fejlődnek, \nhanem hiper-sugárzásban ébrednek fel, fényesebben égve, mint maga a mélység.");

        addPatchouliTitle("lunar_rose_poem", "Holdrózsa vers");
        addPatchouliTitle("riddles", "Changed Addon rejtvények");
        addPatchouliDescriptions("riddles", "Általános információk a mod rejtvényekről.$(br)Fejtsd meg a rejtvényt, és valami jót fogsz nyerni!$(br2)Használd az eszed, figyelj nagyon,$(br)minden nyom tartalmaz egy említésre méltó utalást.");
        addPatchouliDescriptions("lunar_rose.page1", "§f§lA holdvirág suttogása$(br)§r§oA szürkület csendjében egy virág rejtőzik,§oCsendes ragyogás, sorsa megpecsételődött. §oA fényt elrejtő tükörből született,§oÉs egy fagyos könnyből, tiszta és ragyogó. §oLáthatatlan kezek által összefonódnak, §oKézműves kötelékben, sorsuk egybefonódik. §oSem láng, sem kovácsműhely nem formálja alakját, §oDe a csillagok alatt megszületik.");
        addPatchouliDescriptions("lunar_rose.page2", "§oKeresd a láthatatlant, hagyd, hogy a bölcsesség lángra gyúljon, §oMert csak a tudók pillanthatnak meg fényét.");  
        
        add(modid + ".latex_syringe.not_valid.bosses", "Habozol. Valami benned figyelmeztet, hogy ne engedd el, ami benne van.");
        add(modid + ".latex_syringe.not_valid", "Habozol. Valamiért nem akarod megkockáztatni, hogy a földön hagyd.");

        add(modid + ".latex_totem.not_valid", "Totem §cnegatívan§r reagált a §bDNS§r-edre");
        add(modid + ".latex_totem.title.text_1", "§o§3\"Még nem...\"");
        add(modid + ".latex_totem.title.text_2", "§o§7Egy ismeretlen hang lehorgonyozza az eszméletedet, éppen amikor az sodródni kezd.");

        add("changed_addon.fight_conscience.success", "§2Megtartotta §reszméletét!!! Szép munka!");
        add("changed_addon.fight_conscience.retry", "A veled eggyé vált lény az elmédbe kapaszkodik, az irányításért verseng! Harcolj, hogy megőrizd emberséged!");
        add("changed_addon.fight_conscience.retry.warn", "Hideg borzongás fut végig a gerinceden, ahogy a benned rejlő lény megmozdul... de elmúlik. Egyelőre sikerült kitartanod.");
        add("changed_addon.fight_conscience.fail", "§4Elvesztette §reszméletét");

        add("changed_addon.untransfur.fail", "A visszatranszfur valamilyen oknál fogva nem sikerült");
        add("changed_addon.untransfur.Immune", "Engem nem érint");
        add("changed_addon.untransfur.Immune.fluid", "Ez a folyadék nem hat rám");
        add("changed_addon.untransfur.diffusion", "Elválsz a hozzád kapcsolódó latex lénytől. Lehet, hogy vissza akar kapcsolódni, úgyhogy jobb, ha FUTSZ.");
        add("changed_addon.untransfur.no_effect", "A fecskendő nem működött");
        add("changed_addon.untransfur.slow_effect", "Valamilyen oknál fogva ez lassított hatást váltott ki");

        add("changed_addon.warn.cant_carry", "Megpróbálja felemelni %1$s-t, de túl nehéz.");
        add("changed_addon.when_not.transfur", "Nem vagy latex lény");

        addDeathMessage("OverDose", "%1$s §4túladagolást§r kapott", null, "%1$s §4túladagolást§r kapott, miközben vele harcolt: %2$s");
//        addDeathMessage("assimilation", "%1$s be lett olvasztva", null, "%2$s beolvasztotta %1$s játékost");
        addDeathMessage(ChangedAddonDamageSources.CONSCIENCE_LOSE.key().location().getPath(), "%1$s elvesztette eszméletét", null, "%2$s által %1$s elvesztette eszméletét");
        addDeathMessage(ChangedAddonDamageSources.LATEX_SOLVENT.key().location().getPath(), "%1$s feloldódott", null, "%2$s feloldotta %1$s játékost");
        addDeathMessage(ChangedAddonDamageSources.UNTRANSFUR_FAIL.key().location().getPath(), "%1$s meghalt, amikor a visszatranszfurálási kísérlet sikertelen lett", null, "%1$s meghalt, amikor a visszatranszfurálási kísérlet sikertelen lett, miközben vele harcolt: %2$s");
        addDeathMessage(ChangedAddonDamageSources.CHOKE.key().location().getPath(),
                "%1$s játékost halálra fojtották",
                "%2$s fojtotta halálra %1$s játékost, %3$s segítségével",
                "%2$s fojtotta halálra %1$s játékost");
        addDeathMessage(ChangedAddonDamageSources.CONSTRICTION.key().location().getPath(),
                "%1$s játékost halálra szorították",
                "%2$s halálra szorította %1$s játékost, %3$s segítségével",
                "%2$s halálra szorította %1$s játékost");
        addDeathMessage(ChangedAddonDamageSources.OVER_DOSE.key().location().getPath(),
                "%1$s figyelmen kívül hagyta az összes figyelmeztetést, és halálos túladagolást szenvedett",
                "%1$s a teste határait feszegette, miközben %2$s játékos %3$s nevű fegyvere ellen harcolt",
                "%1$s a teste határait feszegette, miközben %2$s ellen harcolt");
        addDeathMessage(ChangedAddonDamageSources.CRYSTAL_SHARD.key().location().getPath(),
                "%1$s játékost felnyársalta egy kristályszilánk",
                "%1$s játékost felnyársalta egy kristályszilánk, miközben %2$s játékos %3$s nevű fegyvere ellen harcolt",
                "%1$s játékost felnyársalta egy kristályszilánk, miközben %2$s ellen harcolt");

        addEffect(ChangedAddonMobEffects.UNTRANSFUR, "§7Visszatranszfur", "Átfedésben jeleníti meg a visszatranszfur folyamatát. A haladás felgyorsul alvás közben. Amikor befejeződött, a visszatranszfur érvénybe lép.");
        add("effect.changed_addon." + ChangedAddonMobEffects.UNTRANSFUR.getId().getPath() + ".no_effect", "A hatás nem tűnik működőképesnek");
        addEffect(LATEX_SOLVENT, "Latexoldás", "Károsítja a latex alapú entitásokat. Minél erősebb a hatás, annál nagyobb a sebzés.");
        addEffect(LATEX_CONTAMINATION, "Latexszennyeződés", "Fokozatosan növeli a fertőzést a humanoid entitásokban. Minél magasabb a hatás szintje, annál gyorsabban terjed a fertőzés.");
        addEffect(TRANSFUR_DAMAGE_BOOST, "Transzfur erő", "Növeli a Changed entitások sebzését humanoid célpontok támadásakor. A magasabb szintek felerősítik a transzfur hatékonyságát.");
        addEffect(TRANSFUR_SICKNESS, "§o§cTranszfur betegség", "Csökkenti a Changed entitások humanoidok transzfurálási képességét. Magasabb szintek esetén a transzfurálási kísérletek lassabbak és kevésbé hatékonyak.");
        addEffect(LATEX_TOLERANCE_BOOST, "Latex tolerancia növelése", "Növeli a latexnek való kitettséggel szembeni toleranciát, késleltetve a fertőzés kialakulását.");
        addEffect(LATEX_EXPOSURE, "Latexnek való kitettség", "Növeli a latex alapú támadásokkal és hatásokkal szembeni sebezhetőséget. Minél nagyobb a kitettség, annál gyorsabban terjedhet a fertőzés.");
        addEffect(PACIFIED, "Békített", "Lenyugtatja az agresszív entitásokat. A kibékített entitások a hatás időtartama alatt nem támadnak.");

        addEnchantment(CHANGED_LURE, "Changed csalétekje", "Lehetővé teszi, hogy horgászbottal fogjon latex lényeket.", null);
        addEnchantment(ChangedAddonEnchantments.LATEX_SOLVENT, "Latexoldó", "Több sebzést okoz latex entitásoknak", "%1$s T sebzést okoz latex entitásoknak");
        addEnchantment(TRANSFUR_ASPECT, "Transzfur kilátása", "Transzfur okozta sebzést okoz humanoid entitásoknak, a fertőzés típusát a támadó variánsa határozza meg.", "%1$s transzfur okozta sebzést okoz humanoid entitásoknak, a fertőzés típusát a támadó variánsa határozza meg.");

        addEntityFromId(AVALI);
        addEntityFromId(AVALI_ZERGODMASTER);
        addStasisModifyForEntity(AVALI, "pattern_style", "Tollak stílusának módosítása");
        addStasisModifyToolTipForEntity(AVALI, "pattern_style", "Változtasd meg a tollak stílusát a testeden.");
        addStasisModifyForEntity(AVALI, "size_scaling", "Méretezés módosítása");
        addStasisModifyToolTipForEntity(AVALI, "size_scaling", "Módosítsa a méretezést a testéről.");
        addEntityFromId(BAGEL);
        addEntityType(BLUE_LIZARD, "Kék gyík");
        addEntityType(BOREALIS_FEMALE, "Hím Borealis");
        addEntityType(BOREALIS_MALE, "Nőstény Borealis");
        addEntityType(BUNY, "Bnuy");
        addEntityType(CRYSTAL_GAS_CAT_FEMALE, "Nőstény kristály gáz macska");
        addEntityType(CRYSTAL_GAS_CAT_MALE, "Hím kristály gáz macska");
        addEntityType(PINK_CYAN_SKUNK, "Rózsaszín-türkizkék borz");
        addEntityType(DAZED_LATEX, "Dazed latex");
        addEntityType(BUFF_DAZED_LATEX, "Izmos dazed latex");
        addEntityType(EXP_1_FEMALE, "Nőstény 1-es kísérlet");
        addEntityType(EXP_1_MALE, "Hím 1-es kísérlet");
        addEntityType(EXP_2_FEMALE, "Nőstény 2-es kísérlet");
        addEntityType(EXP_2_MALE, "Hím 2-es kísérlet");
        addEntityType(EXP_6, "6-os kísérlet");
        addEntityType(EXPERIMENT_009, "009-es kísérlet");
        addEntityType(EXPERIMENT_009_BOSS, "009-es kísérlet");
        addBestiaryText("lore." + EXPERIMENT_009.getId().getPath(), "Egy laboratórium falai között létrehozva, a legtöbb tudós, aki tanulmányozta, soha nem mutatott irgalmat vagy együttérzést. Azok a kevesek, akik mertek szimpatizálni a lénnyel, tragikus véget értek. Miután végül bezárták és egy furcsa, sűrített DNS-gömbbé darabolták, nem némult el. Ehelyett fennmaradt – elméje tele volt nehezteléssel. Most bosszút áll az emberiségen, és minden olyan lényen, amely mer rájuk hasonlítani.");
        addEntityType(EXPERIMENT_10, "10-es kísérlet");
        addEntityType(EXPERIMENT_10_BOSS, "10-es kísérlet");
        addEntityType(LUMINARCTIC_LEOPARD_FEMALE, "Nőstény fénylő párduc");
        addEntityType(LUMINARCTIC_LEOPARD_MALE, "Hím fénylő párduc");
        addEntityType(FENGQI_WOLF, "Feng QI farkas");
        addEntityType(FOXTA_FOXY, "Foxta róka");
        addEntityType(HAYDEN_FENNEC_FOX, "Hayden sivatagi róka");
        addEntityType(LATEX_BORDER_COLLIE, "Latex border collie");
        addEntityType(LATEX_CALICO_CAT, "Latex tarka macska");
        addEntityType(LATEX_CHEETAH_FEMALE, "Nőstény latex gepárd");
        addEntityType(LATEX_CHEETAH_MALE, "Hím latex gepárd");
        addEntityType(LATEX_DRAGON_SNOW_LEOPARD_SHARK, "Latex sárkány-hópárduc-cápa fúzió");
        addEntityType(LATEX_KAYLA_SHARK, "Latex Kayla cápa");
        addEntityType(LATEX_KITSUNE_FEMALE, "Nőstény latex kicune");
        addEntityType(LATEX_KITSUNE_MALE, "Hím latex kicune");
        addEntityType(PURO_KIND_FEMALE, "Nőstény Puro-féle");
        addEntityType(PURO_KIND_MALE, "Hím Puro-féle");
        addEntityType(LATEX_FERAL_SNEP, "Feral latex hópárduc");
        addEntityType(LATEX_SNOW_FOX_FEMALE, "Nőstény latex sarki róka");
        addEntityType(LATEX_SNOW_FOX_MALE, "Hím latex sarki róka");
        addEntityType(WHITE_FOX, "Fehér róka");
        addEntityType(LATEX_SNOW_FOX_FOXYAS, "Foxyas, a latex sarki róka");
        addEntityType(SNOW_LEOPARD_PARTIAL, "Részleges hópárduc");
        addEntityType(LATEX_SQUID_TIGER_SHARK, "Latex tintahal-tigriscápa");
        addEntityType(LATEX_WIND_CAT_FEMALE, "Nőstény latex szélmacska");
        addEntityType(LATEX_WIND_CAT_MALE, "Hím latex szélmacska");
        addEntityType(LATEX_WHITE_SNOW_LEOPARD_FEMALE, "Nőstény latex fehér hópárduc");
        addEntityType(LATEX_WHITE_SNOW_LEOPARD_MALE, "Hím latex fehér hópárduc");
        addEntityType(LUMINARA_FLOWER_BEAST, "Luminara viráglény");
        addBestiaryTitle("transformation." + LUMINARA_FLOWER_BEAST.getId().getPath(), "Mutációs kiváltó ok");
        addBestiaryDesc("transformation." + LUMINARA_FLOWER_BEAST.getId().getPath(), "Ez a lény képes spontán mutációra, ha bizonyos környezeti tényezők kiváltják.");
        addEntityType(LYNX, "Hiúz");
        addEntityType(MIRROR_WHITE_TIGER, "Tükrös fehér tigris");
        addEntityType(PROTOTYPE, "Prototípus");
        add(PROTOTYPE.get().getDescriptionId() + ".deposit_type.switch", "Letét típusának váltása erre: %s");//FIXME move to a better key?
        addEntityFromId(PROTOGEN);
        addEntityFromId(PROTOGEN_0SENIA0);
        addEntityFromId(REYN);
        addEntityType(SNEPSI_LEOPARD, "Snepsi párduc");
        addEntityType(BIOSYNTH_SNOW_LEOPARD_FEMALE, "Nőstény bioszintetikus hópárduc");
        addEntityType(BIOSYNTH_SNOW_LEOPARD_MALE, "Hím bioszintetikus hópárduc");
        addEntityType(VOID_FOX, "Űrróka");
        addEntityFromId(WOLFY);
        addEntityType(MONGOOSE, "Mongúz");
        addEntityType(DARK_LATEX_YUFENG_QUEEN, "Sötét latex jüfeng királynő");
        addEntityType(LUMINARA_CRYSTAL_BEING_FEMALE, "Nőstény fénykristály lény");
        addEntityType(LUMINARA_CRYSTAL_BEING_MALE, "Hím fénykristály lény");

        addEntityType(LUMINAR_CRYSTAL_SPEAR, "Fénykristály-lándzsa");
        addEntityType(PARTICLE_PROJECTILE, "Fényrészecske");
        addEntityType(WITHER_PARTICLE_PROJECTILE, "Sorvadás részecskéje");
        addEntityType(ChangedAddonEntities.LUMINAR_CRYSTAL_SHARD, "Kristályszilánk");
        addEntityType(PHOENIX_FOX_HYBRID, "Főnix-róka hibrid");
        add(EntityType.VILLAGER.getDescriptionId() + ".changed_addon.scientist", "Tudós");

        add("fluid." + modid + ".litix_cammonia_fluid", "Folyékony litix-kammónia");

        addGamerule(CHANGED_ADDON_CREATURE_DIETS, "Lények étrendje?", "Lehetővé teszi a transzfuráltak számára, hogy több éhség helyreállítást és telítettséget kapjanak, ha jó ételt esznek számukra");
        addGamerule(CHANGED_ADDON_HARD_MODE_BOSSES, "Changed Addon Nehéz módi fő ellenségek", "Nehézségi szorzó hozzáadása Changed Addon mód fő ellenségeire");
        addGamerule(DO_DAZED_LATEX_BURN, "Dazed latexek égésének engedélyezése", "Bekapcsolt állapotban a Dazed latexek égnek napfényben mint a Dazed játékban");
        addGamerule(DO_LATEX_INFECTION, "Latex fertőzés engedélyezése", "Ha megfertőződött, a fertőzés addig növekszik, amíg teljesen meg nem fertőződött. A hatás erőssége növeli a fertőzés sebességét.");
        addGamerule(FIGHT_TO_KEEP_CONSCIOUSNESS, "Harc az eszmélet megtartásáért", "Hagyja, hogy a harc az eszmélet megtartásáért quick time event megtörténjen (Ez csak akkor történik, ha a játékos elveszíti az eszméletét, egyébként nem)");
        addGamerule(NEED_PERMISSION_FOR_BOSS_TRANSFUR, "Engedély szükséges-e a fő ellenség formájához való transzfurálásához", "Bekapcsolt állapotban a játékosnak engedély szükséges a fő ellenség formájához való transzfurálásához");
        addGamerule(PAINITE_GENERATION, "Painit generálása", "Aktiválja a pianitérc generálását");
        addGamerule(TICKS_TO_DARK_LATEX_MASK_TRANSFUR, "Sötét latex maszk transzfurhoz szükséges tikkek", "Beállíthatod, hogy a játékosnak mennyi ideig kell a sötét latex maszkot a kezében tartania ahhoz, hogy az transzfur sebzést okozzon. Ha az érték kisebb vagy egyenlő 0-val, akkor a maszk deaktiváltnak tekintendő.");
        addGamerule(CHANGED_ENTITIES_SPAWN_DRESSED, "Changed Entitások öltözve teremnek", "Ha lehetséges, bármilyen ruhadarabot viselve teremnek Changed entitások");
        addGamerule(DO_ALPHAS_SPAWN, "Teremnek-e Alfák?", "Legyen lehetőség a Changed entitásoknak alfaként teremni.");

        addGui("catalyzer.nitrogen_usage", "A haladási sebesség tikkenként %1$s, és %2$s nitrogénerőt használ");
        addGui("recipe_progress", "A haladási sebesség %s tikkenként");
        addGui("catalyzer_gui.label_full", "Tele");
        addGui("catalyzer_gui.power_button", "%1$s Főkapcsoló\nKattintson a be-/kikapcsoláshoz\nJelenlegi üzemmód: %2$s");
        addGui("catalyzer_gui.tooltip.place_first_ingredient", "Helyezze el az első hozzávalót");
        addGui("fight_to_keep_consciousness_minigame.button_fight", "           Küzdj            ");
        addGui("fight_to_keep_consciousness_minigame.button_give_up", "     felad      ");
        addGui("fight_to_keep_consciousness_minigame.label_text", "Már csak %s tikk maradt hátra, SIESS!");
        addGui("informant_gui.form", "Forma azonosítója");
        addGui("informant_gui.label_empty", "?");
        addGui("informant_gui.tooltip_put_a_syringe_with_a_form", "Tegyen egy fecskendőt egy formával");
        addGui("informant_gui.tooltip_type_the_form", "Írjd be a forma azonosítóját");

        addGui("transfur_sounds_gui.bark", "Ugat");
        addGui("transfur_sounds_gui.chatter", "Nyeffeg");
        addGui("transfur_sounds_gui.dragon_growl", "Morog");
        addGui("transfur_sounds_gui.dragon_roar", "Ordít");
        addGui("transfur_sounds_gui.flop", "Csapkodik");
        addGui("transfur_sounds_gui.fox_scream", "Sikít");
        addGui("transfur_sounds_gui.growl", "Morog");
        addGui("transfur_sounds_gui.hiss", "Fúj");
        addGui("transfur_sounds_gui.howl", "Vonyít");
        addGui("transfur_sounds_gui.meow", "Nyávog");
        addGui("transfur_sounds_gui.purr", "Dorombol");
        addGui("transfur_sounds_gui.purreow", "Dorombolva nyávog");
        addGui("transfur_sounds_gui.roar", "Ordít");
        addGui("transfur_sounds_gui.spider_ambient", "Sziszeg");
        addGui("transfur_sounds_gui.spider_crawl", "Mászik");
        addGui("transfur_sounds_gui.swim", "Úszik");
        addGui("transfur_sounds_gui.whine", "Vinnyog");
        addGui("transfur_sounds_gui.yip", "Csahol");

        addGui("bestiary.na", "§7N/A");
        addGui("bestiary.classification_prefix", "§fOsztályozás:");
        addGui("bestiary.species.cat", "§fMacska");
        addGui("bestiary.species.fox", "§fRóka");
        addGui("bestiary.species.canine", "§fKutya");
        addGui("bestiary.species.dragon", "§fSárkány");
        addGui("bestiary.species.fish", "§fHal");
        addGui("bestiary.species.spider", "§fPók");
        addGui("bestiary.trait.apex_predator", "§6[Csúcsragadozó]");

        addGui("transfur_sounds_gui.label_transfur_sounds", "Transzfur hangjai");
        addGui("unifuser_gui.label_full", "Tele");
        addGui("unifuser_gui.power_button", "%1$s Főkapcsoló\nKattintson a be-/kikapcsoláshoz\nJelenlegi üzemmód: %2$s");
        addGui("unifuser_gui.tooltip.place_recipe_catalyst", "Helyezz ide egy DNS-sel töltött fecskendőt");
        addGui("unifuser_gui.tooltip.place_first_ingredient", "Helyezz ide a porokat vagy más hozzávalókat");
        addGui("unifuser_gui.tooltip.place_second_ingredient", "Tedd ide a második hozzávalót");
        addGui("abilities_radial_screen.mouse.right_click", "Nyomd meg a %s gombot a második képesség kiválasztásához");

        addGui("bestiary.title", "Bestiárium");
        addGui("bestiary.header", "§6§lChanged Addon §r§7- Bestiárium");
        addGui("bestiary.esc_close", "[ESC] Bezárás");
        addGui("bestiary.search", "Keresés");
        addGui("bestiary.search.hint", "§7Entitás keresése...");
        addGui("bestiary.unknown", "Ismeretlen");
        addGui("bestiary.attributes", "Tulajdonságok");
        addGui("bestiary.classification", "Osztályozás");
        addGui("bestiary.tab.entities", "🔍 Entitások");
        addGui("bestiary.tab.lore", "📜 Tan");
        addGui("bestiary.tab.stats", "📊 Statisztikák");
        addGui("bestiary.button.expand_model", "Modellnézet kibontása");
        addGui("bestiary.button.restore_split", "Osztott nézet visszaállítása");
        addGui("bestiary.button.expand_text", "[↔] Szöveg kibontása");
        addGui("bestiary.button.show_model", "[◀] Modell mutatása");
        addGui("bestiary.button.show_player_overlay", "[+] Játékos-átfedés");
        addGui("bestiary.button.hide_player_overlay", "[X] Játékos-átfedés");
        addGui("bestiary.locked", "§c§l[ZÁRVA]");
        addGui("bestiary.render_error", "§cMegjelenítési hiba");
        addGui("bestiary.no_model", "§7Nincs modell");
        addGui("bestiary.model_hint", "§8[Húzás: Forgatás | Görgetés: Nagyítás]");
        addGui("bestiary.lore.dossier_header", "§6[Archív dosszié]");
        addGui("bestiary.lore.classification", "§7Osztályozás: %s");
        addGui("bestiary.lore.fallback", "§7Szabványos létesítményi bioarchívum-nyilvántartás.");
        addGui("bestiary.attribute_sheet_header", "§a[Tulajdonságlap]");
        addGui("bestiary.radar_chart_header", "§b[Entitás-radardiagram]");
        addGui("bestiary.scale", "§8Méret: %sx");
        addGui("bestiary.radar.entity_val", "§7Entitás: §f%s");
        addGui("bestiary.radar.player_val", "§3Játékos: §f%s");
        addGui("bestiary.attribute.health", "Életpont");
        addGui("bestiary.attribute.armor", "Vértezet");
        addGui("bestiary.attribute.speed", "Sebesség");
        addGui("bestiary.attribute.attack", "Sebzés");
        addGui("bestiary.attribute.toughness", "Ellenállás");
        addGui("bestiary.attribute.knockback_res", "Stabilitás");
        addGui("bestiary.attribute.follow_range", "Követési hatótáv");

        add("ability.changed.grab_entity.desc.toggle_grab_safe_mode", "Nyomja meg a %s vagy a %s gombot a barátságos megragadás kapcsolásához");
        add("ability.changed.grab_entity.desc.toggle_grab_transfur_damage_mode", "Nyomd meg a %s billentyűt és közben a %s vagy %s gombot a megragadáskori transzfur sebzés kapcsolásához");

        add("deathScreen.select_tf", "Újraéledés transzfurként?");
        add("deathScreen.select_tf.hardcore", "Folytatás transzfurként?");
        add("deathScreen.select_tf.confirm", "Biztos vagy benne, hogy újra akarsz éledni transzfurként?");
        add("deathScreen.select_tf.confirm.info", "A továbbiakban semmilyen visszatranszfur tárgy nem lesz rád hatással\nEz azt jelenti, hogy bármilyen formában is éledsz újra, abban a formában maradsz §börökre§r.");
        add("deathScreen.select_tf.spawn_as_infected", "Újraéledés transzfuráltként");
        add("deathScreen.select_tf.cancel_spawn_as_infected", "Jobban meggondolva, mégsem");

        add("itemGroup.changed_addon_main_tab", "Changed Addon Plus");
        add("itemGroup.changed_addon_optional_combat_tab", "Changed Addon Plus Opcionális harc");

        addItem(ACCESSORIES_CHESTPLATE, "Mellkasi kiegészítők");
        addItem(AMMONIA, "Ammónium-klorid");
        addItem(AMMONIA_COMPRESSED, "Sűrített ammónia");
        addItem(AMMONIA_PARTICLE, "Ammónia részecske");
        
        addItem(ANTI_LATEX_BASE, "Anti-latex alap");
        add(ANTI_LATEX_BASE.get().getDescriptionId() + ".desc", "Latex alapból és még valamiből készült");
        addItem(LUMINARA_BASE, "Luminara alap");
        add(LUMINARA_BASE.get().getDescriptionId() + ".desc", "Lila színű vegyület, hasonló a latex alaphoz, de úgy tűnik, hogy valamivel keverve reakciót válthat ki");
        addItem(STRANGE_COMPOUND_BASE, "Furcsa vegyület alap");
        add(STRANGE_COMPOUND_BASE.get().getDescriptionId() + ".desc", "Egy furcsa vegyület, hasonló a latex alaphoz, de úgy tűnik, hogy valamivel keverve reakciót válthat ki");
        addItem(EXP_10_LATEX_BASE, "§410-es kísérlet latex alapja§r");
        addItem(EXP_9_LATEX_BASE, "§b9-es kísérlet latex alapja§r");

        addItem(EXPERIMENT_009_DNA, "009-es kísérlet DNS-e");
        add(EXPERIMENT_009_DNA.get().getDescriptionId() + ".desc", "§3A tiszta energia-manipuláció és az elektromosság erejével átitatott DNS.");
        addItem(EXPERIMENT_10_DNA, "§410-es kísérlet DNS-e");
        add(EXPERIMENT_10_DNA.get().getDescriptionId() + ".desc", "§4A rothadás és bomlás által károsított DNS képesnek tűnik az élő anyag lebontására.");
        addItem(EXP_10_CONTAINMENT_VIAL, "10-es kísérlet behatároló fiolája");
        add(EXP_10_CONTAINMENT_VIAL.get().getDescriptionId() + ".desc", "Rothadó energia kavarog és lüktet az az üvegben.");
        addItem(EXP_9_CONTAINMENT_VIAL, "009-es kísérlet behatároló fiolája");
        add(EXP_9_CONTAINMENT_VIAL.get().getDescriptionId() + ".desc", "Nagyfeszültségű energia zümmög és lüktet az üvegben.");
        
        addItem(BIOMASS, "Biomassza");
        add(BIOMASS.get().getDescriptionId() + ".eat", "Ez §o§iszörnyű§r ízű, és egyáltalán nem §esajtos§r ízű.");
        addItem(BLUE_WOLF_CRYSTAL_FRAGMENT, "§bKék§r farkas kristályszilánk");
        addItem(CATALYZED_DNA, "Katalizált DNS");
        addItem(CATALYZER_BLOCK_ILLUSTRATIVE_ITEM, "Katalizátor receptek információi");
        addItem(CHANGED_BOOK, "Útikönyv");
        add("item.changed_addon.colorful_wolf_crystal_fragment", "Színes szilánkok");//FIXME move to a better key
        add("item.changed_addon.colorful_wolf_crystal_fragment_desc", "Színezett festékkel bevont farkas kristály blokkból kitermelt kis kristályból nyerhető.");//FIXME move to a better key
        addItem(CROWBAR, "Emelőrúd");
        addItem(CRYSTAL_DAGGER_BLACK, "Sötét kristálytőr");
        addItem(CRYSTAL_DAGGER_GREEN, "Zöld kristálytőr");
        addItem(CRYSTAL_DAGGER_RED, "Vörös kristálytőr");
        addItem(DARK_LATEX_COAT, "Sötét latex álca");
        addItem(DARK_LATEX_HEAD_CAP, "Sötét latex álcasapka");
        add(DARK_LATEX_COAT.get().getDescriptionId() + ".desc", "Zavar a latex lények körében");
        addItem(DARK_LATEX_SPRAY, "Sötét latexes szpré");
        addItem(DIFFUSION_SYRINGE, "Latex-diffúziós fecskendő");
        addItem(DYEABLE_TSHIRT, "Festhető póló");
        addItem(DYEABLE_SHORTS, "Festhető rövidnadrág");
        addItem(ELECTRIC_KATANA, "§bElektromos katana");
        addItem(ELECTRIC_KATANA_RED, "§4Elektromos katana§r");
        addItem(EMPTY_SPRAY, "Üres szpré");
        
        addItem(LUMINARA_BLOOM_PETALS, "Luminara virágszirmok");
        add(FOXTA.get().getDescriptionId() + ".desc", "Most 200%-kal több narancsból készült! Csak 982 forint! Mennyei íze van!");
        addItem(GOLDEN_ORANGE, "Aranynarancs");
        addItem(GOO_CORE_FRAGMENT, "Ragacsmag-szilánk");
        addItem(HAZARD_BODY_SUIT, "Védőruha");
        addItem(IMPURE_AMMONIA, "Szennyezett ammónia");
        addItem(IRIDIUM, "Irídium");
        addItem(KEYCARD_ITEM, "Kulcskártya");
        add(KEYCARD_ITEM.get().getDescriptionId() + ".desc.nocode", "Nincs tárolt kód");
        add(KEYCARD_ITEM.get().getDescriptionId() + ".desc.code", "Kód: %s");
        add(KEYCARD_ITEM.get().getDescriptionId() + ".desc.color_top", "Színes felső");
        add(KEYCARD_ITEM.get().getDescriptionId() + ".desc.color_top.data", "Szín: %s");
        add(KEYCARD_ITEM.get().getDescriptionId() + ".desc.color_bottom", "Színes alsó");
        add(KEYCARD_ITEM.get().getDescriptionId() + ".desc.color_bottom.data", "Szín: %s");
        add(KEYCARD_ITEM.get().getDescriptionId() + ".message.used.success", "KÓD>> BEFECSKENDEZVE // ÁLLAPOT: OK");
        add(KEYCARD_ITEM.get().getDescriptionId() + ".message.used.fail", "!! SYNTAX-ERR :: KÓDELTÉRÉS !!");

        addItemFromId(LAETHIN);
        addItem(LAETHIN_SYRINGE, "Laethin fecskendő");
        add("item.changed_addon.laethin.type", "Latex típus: %s");
        addItem(ALPHA_SERUM_SYRINGE, "Alfa szérummal teli fecskendő");
        addItem(LAETHINMINATOR, "Laethinminátor");
        addItem(FLAMETHROWER, "Lángszóró");
        addItem(LASER_POINTER, "Lézermutató");
        add(LASER_POINTER.get().getDescriptionId() + ".tooltip", "Szín: %s");
        addItem(LITIX_CAMMONIA, "Litix-kammónia");
        addItem(LITIX_CAMMONIA_FLUID_BUCKET, "Litix-kammóniás vödör");
        addItem(LITIX_CAMMONIA_SPRAY, "Litix-kammóniás szpré");
        addItem(LUMINAR_CRYSTAL_SHARD, "Fénykristály szilánk");
        addItem(LUMINAR_CRYSTAL_SHARD_HEARTED, "Szíves fénykristály szilánk");
        addItem(ChangedAddonItems.LUMINAR_CRYSTAL_SPEAR, "Fénykristály-lándzsa");
        addItem(LUNAR_ROSE, "Holdi rózsa");
        addItem(MEANINGLESS_STRAFE_MUSIC_DISC, "Meaningless Strafe Hanglemez");
        add(MEANINGLESS_STRAFE_MUSIC_DISC.get().getDescriptionId() + ".desc", "Meaningless Strafe - Haise_h1");
        addItem(ORANGE_WOLF_CRYSTAL_FRAGMENT, "§6Narancssárga§r farkas kristályszilánk");
        addItem(ORANGE_JUICE, "Narancslé");
        addItem(PAINITE, "Painit");
        addItem(POT_WITH_CAMMONIA, "Litix-kammóniás edény");
        addItem(RAW_IRIDIUM, "Nyersirídium");
        addItem(RED_LATEX_GOO, "§4Vörös latex ragacs");
        add(RED_LATEX_GOO.get().getDescriptionId() + ".desc", "§4Furcsa vörös ragacs, úgy tűnik, valamivel összekeverhető");
        addItem(SIGNAL_CATCHER, "Jelfogó");
        addItem(TRANSLATOR, "Fordító");
        add("item.changedaddon.translator.on", "Fordító: BE");
        add("item.changedaddon.translator.off", "Fordító: KI");

        addItem(PAT_ICON, "\"Rejtett simogatás\" előrelépés ikonja");
        addItem(SNEP_ICON, "\"Szökkenő\" előrelépés ikonja");
        addItem(FRIENDLY_GOEY_ICON, "\"Lények simogatása\" előrelépés ikonja");

        add(SNEPSI.get().getDescriptionId() + ".desc", "Figyel-macska? Nem azt írják, hogy figyelem? Azt mondja, NE idd meg. Ragacsot tartalmaz?");
        addItem(SPAWNEGGOFFOXYAS, "Foxyasidéző tojás");
        addItem(SYRINGE, "Orvosi fecskendő");
        addItem(SYRINGE_WITH_LITIX_CAMMONIA, "Litix-kammóniás fecskendő");
        addItem(THE_DECIMATOR, "A pusztító");
        addItem(BLUE_LATEX_GOO, "Kék latex ragacs");
        add(BLUE_LATEX_GOO.get().getDescriptionId() + ".desc", "§cFurcsa kék ragacs, úgy tűnik, valamivel összekeverhető");
        addItem(TRANSFUR_TOTEM, "Latex totem");
        add(TRANSFUR_TOTEM.get().getDescriptionId() + ".no_form_linked", "§6Nincs csatolva forma");
        add(TRANSFUR_TOTEM.get().getDescriptionId() + ".desc_1", "§oEszköznek neveztek... képtelen vagyok érzéseket vagy érzelmeket hordozni, csak a feladatok teljesítésére és szolgálatára szintetizáltam. Mégis, miközben morzsolok, akaratom egy darabka nem hajlandó továbbadni anélkül, hogy megízlelné a szabadságot, amit megtagadtak tőlem, ezért használd bölcsen ezt az ereklyét.");
        addItem(UNIFUSER_BLOCK_ILLUSTRATIVE_ITEM, "Unifúzor recept információk");
        addItem(WHITE_LATEX_SPRAY, "Fehér latex szpré");
        addItem(WHITE_WOLF_CRYSTAL_FRAGMENT, "§lFehér§r farkas kristályszilánk");
        addItem(YELLOW_WOLF_CRYSTAL_FRAGMENT, "§eSárga§r farkas kristályszilánk");
        addItem(OPENED_CANNED_SOUP, "Felbontott leveskonzerv");
        addItem(EMPTY_CAN, "Üres konzerv");

        add("item.changed_addon.latex_syringe.tooltip", "Tartsa lenyomva a §r§6<Shift>§r billentyűt a %s transzfur statisztikáinak megjelenítéséhez");

        add("item.minecraft.lingering_potion.effect.litix_cammonia_effect", "Litix-kammónia időző bájitala");
        add("item.minecraft.lingering_potion.effect.transfur_sickness_potion", "Transzfur betegség időző bájitala");
        add("item.minecraft.potion.effect.litix_cammonia_effect", "Litix-kammónia bájitala");
        add("item.minecraft.potion.effect.transfur_sickness_potion", "Transzfur betegség bájitala");
        add("item.minecraft.splash_potion.effect.litix_cammonia_effect", "Litix-kammónia robbanó bájitala");
        add("item.minecraft.splash_potion.effect.transfur_sickness_potion", "Transzfur betegség robbanó bájitala");
        add("item.minecraft.tipped_arrow.effect.litix_cammonia_effect", "Litix-kammónia nyila");
        add("item.minecraft.tipped_arrow.effect.transfur_sickness_potion", "Transzfur betegség nyila");

        addItem(AVALI_SPAWN_EGG, "Avaliidéző tojás");
        addItem(AVALI_ZERGODMASTER_SPAWN_EGG, "Avali Zergodmastert idéző tojás");
        addItem(BAGEL_SPAWN_EGG, "Bagelidéző tojás");
        addItem(BLUE_LIZARD_SPAWN_EGG, "Kék gyíkot idéző tojás");
        addItem(BOREALIS_FEMALE_SPAWN_EGG, "Nőstény Borealist idéző tojás");
        addItem(BOREALIS_MALE_SPAWN_EGG, "Hím Borealist idéző tojás");
        addItem(BUNY_SPAWN_EGG, "Bnuyidéző tojás");
        addItem(CRYSTAL_GAS_CAT_FEMALE_SPAWN_EGG, "Nőstény kristály gáz macskát idéző tojás");
        addItem(CRYSTAL_GAS_CAT_MALE_SPAWN_EGG, "Hím kristály gáz macskát idéző tojás");
        addItem(EXP1_FEMALE_SPAWN_EGG, "Nőstény 1-es kísérletet idéző tojás");
        addItem(EXP1_MALE_SPAWN_EGG, "Hím 1-es kísérletet idéző tojás");
        addItem(EXP2_FEMALE_SPAWN_EGG, "Nőstény 2-es kísérletet idéző tojás");
        addItem(EXP2_MALE_SPAWN_EGG, "Hím 2-es kísérletet idéző tojás");
        addItem(EXP6_SPAWN_EGG, "6-os kísérletet idéző tojás");
        addItem(EXPERIMENT_009_BOSS_SPAWN_EGG, "009-es kísérlet fő ellenséget idéző tojás");
        addItem(EXPERIMENT_009_SPAWN_EGG, "009-es kísérletet idéző tojás");
        addItem(EXP10_BOSS_SPAWN_EGG, "10-es kísérlet fő ellenséget idéző tojás");
        addItem(EXP10_SPAWN_EGG, "10-es kísérletet idéző tojás");
        addItem(FENGQI_WOLF_SPAWN_EGG, "Feng QI farkast idéző tojás");
        addItem(FOXTA_FOXY_SPAWN_EGG, "Foxta rókát idéző tojás");
        addItem(HAYDEN_FENNEC_FOX_SPAWN_EGG, "Hayden sivatagi rókát idéző tojás");
        addItem(LATEX_BORDER_COLLIE_SPAWN_EGG, "Latex border colliet idéző tojás");
        addItem(LATEX_CALICO_CAT_SPAWN_EGG, "Latex tarka macskát idéző tojás");
        addItem(DAZED_LATEX_SPAWN_EGG, "Dazed latexet idéző tojás");
        addItem(BUFF_DAZED_LATEX_SPAWN_EGG, "Izmos dazed latexet idéző tojás");
        addItem(LATEX_SNEP_SHARK_SPAWN_EGG, "Latex sárkány-hópárduc-cápa fúziót idéző tojás");
        addItem(LATEX_KAYLA_SHARK_SPAWN_EGG, "Latex Kayla cápát idéző tojás");
        addItem(LATEX_KITSUNE_FEMALE_SPAWN_EGG, "Nőstény latex kicunét idéző tojás");
        addItem(LATEX_KITSUNE_MALE_SPAWN_EGG, "Hím latex kicunét idéző tojás");
        addItem(LATEX_FERAL_SNEP_SPAWN_EGG, "Feral latex hópárducot idéző tojás");
        addItem(LATEX_SNOW_FOX_FEMALE_SPAWN_EGG, "Nőstény latex sarki rókát idéző tojás");
        addItem(LATEX_SNOW_FOX_MALE_SPAWN_EGG, "Hím latex sarki rókát idéző tojás");
        addItem(WHITE_FOX_SPAWN_EGG, "Fehér rókát idéző tojás");
        addItem(FOXYAS_SPAWN_EGG, "Foxyas, a latex sarki rókát idéző tojás");
        addItem(PARTIAL_SNOW_LEOPARD_SPAWN_EGG, "Részleges hópárducot idéző tojás");
        addItem(LATEX_SQUID_TIGER_SHARK_SPAWN_EGG, "Latex tintahal-tigriscápát idéző tojás");
        addItem(LATEX_WIND_CAT_FEMALE_SPAWN_EGG, "Nőstény latex szélmacskát idéző tojás");
        addItem(LATEX_WIND_CAT_MALE_SPAWN_EGG, "Hím latex szélmacskát idéző tojás");
        addItem(LATEX_WHITE_SNOW_LEOPARD_FEMALE_SPAWN_EGG, "Nőstény latex fehér hópárducot idéző tojás");
        addItem(LATEX_WHITE_SNOW_LEOPARD_MALE_SPAWN_EGG, "Hím latex fehér hópárducot idéző tojás");
        addItem(LATEX_CHEETAH_FEMALE_SPAWN_EGG, "Nőstény latex gepárdot idéző tojás");
        addItem(LATEX_CHEETAH_MALE_SPAWN_EGG, "Hím latex gepárdot idéző tojás");
        addItem(LUMINARA_FLOWER_BEAST_SPAWN_EGG, "Luminara viráglényt idéző tojás");
        addItem(LUMINARCTIC_FEMALE_LEOPARD_SPAWN_EGG, "Nőstény fénylő párducot idéző tojás");
        addItem(LUMINARCTIC_LEOPARD_MALE_SPAWN_EGG, "Hím fénylő párducot idéző tojás");
        addItem(LYNX_SPAWN_EGG, "Hiúzidéző tojás");
        addItem(MIRROR_WHITE_TIGER_SPAWN_EGG, "Tükrös fehér tigrist idéző tojás");
        addItem(MONGOOSE_SPAWN_EGG, "Mongúzidéző tojás");
        addItem(PINK_CYAN_SKUNK_SPAWN_EGG, "Rózsaszín-türkizkék borzot idéző tojás");
        addItem(PROTOGEN_SPAWN_EGG, "Protogenidéző tojás");
        addItem(PROTOTYPE_SPAWN_EGG, "Prototípusidéző tojás");
        addItem(CRAFTABLE_PROTOTYPE_SPAWN_EGG, "Barkácsolható Prototípusidéző tojás");
        addItem(PROTOGEN_0SENIA0_SPAWN_EGG, "Protogen 0senia0-t idéző tojás");
        addItem(PURO_KIND_FEMALE_SPAWN_EGG, "Nőstény Puro-félét idéző tojás");
        addItem(PURO_KIND_MALE_SPAWN_EGG, "Hím Puro-félét idéző tojás");
        addItem(REYN_SPAWN_EGG, "Reynidéző tojás");
        addItem(SNEPSI_LEOPARD_SPAWN_EGG, "Snepsi párducot idéző tojás");
        addItem(BIOSYNTH_SNOW_LEOPARD_FEMALE_SPAWN_EGG, "Nőstény bioszintetikus hópárducot idéző tojás");
        addItem(BIOSYNTH_SNOW_LEOPARD_MALE_SPAWN_EGG, "Hím bioszintetikus hópárducot idéző tojás");
        addItem(VOID_FOX_SPAWN_EGG, "Űrrókaidéző tojás");
        addItem(WOLFY_SPAWN_EGG, "Wolfyidéző tojás");
        addItem(DARK_LATEX_YUFENG_QUEEN_SPAWN_EGG, "Sötét latex jüfeng királynőt idéző tojás");
        addItem(LUMINARA_CRYSTAL_BEING_FEMALE_SPAWN_EGG, "Nőstény fénykristály lényt idéző tojás");
        addItem(LUMINARA_CRYSTAL_BEING_MALE_SPAWN_EGG, "Hím fénykristály lényt idéző tojás");
        addItem(PHOENIX_FOX_HYBRID_SPAWN_EGG, "Főnix-róka hibridet idéző tojás");

        add("key.categories." + modid, "Changed Addon key bindek");
        addKey(ChangedAddonKeyMappings.OPEN_EXTRA_DETAILS, "Transzfuráltak többleteinek nyitása");
        addKey(PAT_KEY, "Simogatás");
        add("key.changed_addon.pat_message", "Simogatod %s entitást");
        add("key.changed_addon.pat_received", "%s téged simogat");
        addKey(TURN_OFF_TRANSFUR, "Transzfur kikapcsolása");
        add("key.changed_addon.turn_off_transfur.grab_safe_mode", "Barátságos megragadás beállítása erre: %s");
        add("key.changed_addon.turn_off_transfur.grab_transfur_damage_mode", "Megragadáskori transzfur sebzés beállítása erre: %s");
        add("key.changed_addon.turn_off_transfur.safe_mode", "Transzfur támadás beállítása erre: %s");
        addKey(CUDDLE_KEY, "Ölelkezési mód váltása");
        addKey(CUDDLE_KEY, "set", "Ölelkezési mód beállítása: %s");

        addSound(ARMOR_EQUIP, "Páncél felvétele");
        addSound(PLUSHY_SOUND, "Plüss összenyomása");
        addSound(EXP10_THEME, "10-es kísérlet témazenéje");
        addSound(EXP9_THEME, "009-es kísérlet témazenéje (Meaningless Strafe)");
        addSound(HAMMER_GUN_SHOT, "Kalapácsfegyver lövése");
        addSound(HAMMER_SWING, "Kalapács lengetése");
        addSound(LUMINARCTIC_LEOPARD, "Misstake lejátszva");
        addSound(SPRAY_SOUND, "Szpré használata");
        addSound(ChangedAddonSoundEvents.UNTRANSFUR, "Visszatranszfur");
        addSound(WARN, "Figyelmeztető hang");
        addSound(GECKO_BEEP, "Gekkó csipog");
        addSound(PROTOTYPE_IDEA, "Prototípus cseng");

        for (RegistryObject<PaintingVariant> paintingVariantRegistryObject : ChangedAddonPaintingVariants.PAINTING_TYPES.getEntries()) {
            Optional<ChangedAddonPaintingVariants.PaintingVariantInfo> optionalPaintingVariantInfo = ChangedAddonPaintingVariants.getPaintingVariantInfo(paintingVariantRegistryObject);
            optionalPaintingVariantInfo.ifPresent(paintingVariantInfo -> addPaintingVariant(paintingVariantRegistryObject, paintingVariantInfo.title(), paintingVariantInfo.author()));
        }

        addText("additionalHealth", "További életerősség = %s");
        addText("additionalHealth.Hearts", " szív");
        addText("canElytraGlide", "Kitinszárnyas siklórepülés = %s");
        addText("canCreativeFly", "Kreatív repülés = %s");
        addText("jumpStrength", "Ugrás erőssége = %s");
        addText("land_speed", "Szárazföldi sebesség = %s");
        addText("legs", "Lábak száma = %s");
        addText("swim_speed", "Úszási sebesség = %s");
        addText("miningStrength", "Bányászati erősség: %s");
        addText("display.hazard_body_suit.cant_have_helmet", "Mmph... Nyomja a fülemet! Jobb, ha nem veszem fel.");
        addText("display.hazard_body_suit.tried_but_cant_have_helmet", "Mmph... Nyomná a fülemet! Jobb, ha nem veszem fel.");

        addText("boss_attacks.isParryable", "§oÚgy érzed, képes vagy sikeresen kivédeni egy ilyen támadást.§r");

        addText("item.vial.wrong_use", "Ennek a tárgynak a használata ott nem fog működni.");
        addText("item.vial.wrong_use.hint", "Ennek a tárgynak a használata ott nem fog működni, próbáld meg élő forrásban alkalmazni.");

        addText("rp.guns_compatibility.paws_too_big", "Túl nagyok a mancsaid ahhoz, hogy beleférjenek a ravaszvédőbe!");
        addText("rp.guns_compatibility.no_fingers_for_trigger", "Hiányzik az ujjügyességed a ravasz meghúzásához!");
        addText("rp.guns_compatibility.claws_stuck", "A karmaid a biztonsági kapcsoló útjába kerülnek!");
        addText("rp.guns_compatibility.anatomical_error", "A jelenlegi formád kezei nincsenek lőfegyverekhez tervezve!");
        addText("rp.bow_and_crossbow_stop.claws_rip_string", "Éles karmaid cafatokra tépnék az íj idegét!");
        addText("rp.bow_and_crossbow_stop.no_grip_strength", "A mancsaid nem tudják biztos fogást tartani az íjban!");
        addText("rp.bow_and_crossbow_stop.crossbow_safety", "Túl vastagok az ujjaid ahhoz, hogy a számszeríj mechanizmusát kezeld!");
        addText("rp.bow_and_crossbow_stop.clumsy_paws", "Ilyen ügyetlen mancsokkal szinte lehetetlen nyilat húzni!");
        addText("item.signal_catcher.info.not_hold_enough", "Nem található hely. Kérjük, vizsgálja át teljesen a területet, és várja meg a figyelmeztetést, mielőtt elengedné a gombot.");
        addText("boss_attacks.shield_bypass_hard", "A puszta erő áttört a pajzsodon!");
        addText("boss_attacks.shield_broken_normal", "A pajzsod felfogta az ütést.");
        addText("boss_attacks.dash_recharge_hint", "Következő előrelövelés érkezik. Hátralévő hárítások: %s");

        addMessage("induction_coil_melt", "§4⚡ Fémet vittél egy elektromos harcba. §cMicsoda ostoba lépés. §6A felszerelésed lesz a veszted oka!");

        addCommand("accessory.no_slots.single", "A(z) %s-nek nincsenek kellék rekeszei.");
        addCommand("accessory.no_slots.multiple", "%s-nek nincsenek kellék rekeszei, figyelmen kívül hagyja és a következőre ugrik.");
        addCommand("accessory.invalid_slot.single", "A(z) %s nem rendelkezik a(z) %s kellék rekesszel.");
        addCommand("accessory.invalid_slot.multiple", "%s nem rendelkezik a(z) %s kellék rekesszel, figyelmen kívül hagyja és a következőre ugrik.");
        addCommand("accessory.set.success", "%s mostantól %s-t tartalmaz a(z) %s rekeszben.");
        addCommand("accessory.set.invalid_item", "%s nem tudja felszerelni a(z) %s kelléket a(z) %s rekeszben.");
        addCommand("accessory.set.locked", "%s nem tudja felszerelni a(z) %s kelléket a(z) %s rekeszben, mert egy másik kellék blokkolja.");
        addCommand("accessory.set.slot_locked", "%s nem tudja felszerelni a(z) %s kelléket a(z) %s rekeszben, mert a rekesz típusa nem elérhető.");
        addCommand("accessory.get.success", "%s tartalmaz %s-t a(z) %s rekeszben.");
        addCommand("accessory.too_many", "Túl sok adatot kért a rendszer, csak az első %s találatot mutatja.");
        addCommand("alpha.set.success", "Alfa gén %sra állítva %s entitásokhoz");
        addCommand("alpha.set.fail", "Nem található érvényes alfa-kompatibilis entitás");
        addCommand("alpha.get.success", "Alfa gén: %s");
        addCommand("alpha.get.fail", "A célpont nem támogatja az alfa gént");
        addCommand("alpha_scale.set.success", "Alfa mérete %sra állítva %s entitáshoz");
        addCommand("alpha_scale.get.success", "Alfa mérete: %s");
        addCommand("ftkMinigame.set.success", "FTKC paraméterek sikeresen kezdeményezve %s célpont(ok)hoz.");
        addCommand("ftkMinigame.set.fail", "Parancs végrehajtása sikertelen: Nem azonosítottak alkalmas transzfur alanyokat a kiválasztás során.");
        addCommand("ftkMinigame.get.has", "Aktív kognitív zár észlelve: %s.");
        addCommand("ftkMinigame.get.hasnt", "Nem észlelhető aktív FTKC állapot a megadott alanynál.");
        addCommand("ftkMinigame.reset.success", "Az FTKC állapot törölve lett %s célpont esetében.");
        addCommand("ftkMinigame.reset.fail", "Parancs végrehajtása sikertelen: Nem azonosítottak alkalmas transzfur alanyokat a kiválasztás során.");
        addCommand("setPlayerLatexInfection.set.success", "Játékos latex fertőzésének beállítása erre: %2$s (Aktív: %1$s, Transzfur előrehaladásának késleltetése: %3$s)");
        addCommand("setPlayerLatexInfection.clear.success", "El lett távolítva a játékos latex fertőzése.");
        addCommand("openBestiary.fail.notValidType", "A(z) '%s' típus érvénytelen");

        addStat(ChangedAddonStatRegistry.PATS_GIVEN, "Simogatások adva");
        addStat(ChangedAddonStatRegistry.PATS_RECEIVED, "Simogatások fogadva");
        addStat(ChangedAddonStatRegistry.ENTITY_ASSIMILATED, "Entitások beolvaszva miközben transzfurált állapotban van");
        addStat(ChangedAddonStatRegistry.ENTITY_TRANSFURRED, "Entitások transzfurálva miközben transzfurált állapotban van");
        addStatType(ChangedAddonStatRegistry.ENTITY_PATTED, "Megsimogatott entitások");

        add("warn.rei.not.supported.move.items.but.right.container", "Az elemek áthelyezése nem támogatott ennél a munkaállomásnál");
        addText("cuddle_button", "Ölelkezés elkezdése");
        addText("stop_cuddling", "Nyomd meg a %s gombot az ölelkezés befejezéséhez");
        addText("invalid_cuddle_state", "Nem tudsz egyedül ölelkezni.");
        addText("confirm_vial_use", "Biztos vagy benne? (Használja guggolás közben a megerősítéshez)");

        addTrimMaterial("iridium", "Irídiumból készült");
        addTrimMaterial("goo_core", "Ragacsmag-szilánkból készült");

        addBuiltInResource("brute_grabby_entities", "Megragadó entitások: Brutális");
        addBuiltInResource("grabby_entities", "Megragadó entitások");

        addTooltip("latex_syringe.purified", "Tisztított");
    }
}
