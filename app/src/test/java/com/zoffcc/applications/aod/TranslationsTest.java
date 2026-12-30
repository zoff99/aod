package com.zoffcc.applications.aod;

import org.junit.Test;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.xml.parsers.DocumentBuilderFactory;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Checks all translations (res/values-xx/strings.xml) against the English
 * texts. A text that is not translated yet is fine: the app shows it in
 * English.
 * ./gradlew :app:testDebugUnitTest
 */
public class TranslationsTest
{
    private static final File RES = new File("src/main/res");
    private static final Pattern PLACEHOLDER = Pattern.compile("%(\\d\\$)?[ds%]");

    @Test
    public void onlyKnownTextsWithTheSamePlaceholders() throws Exception
    {
        Map<String, List<String>> english = read(new File(RES, "values/strings.xml"));
        List<String> problems = new ArrayList<>();
        for (File file : translations())
        {
            for (Map.Entry<String, List<String>> entry : read(file).entrySet())
            {
                String where = file.getParentFile().getName() + " " + entry.getKey();
                List<String> original = english.get(entry.getKey());
                if (original == null)
                {
                    problems.add(where + ": not in values/strings.xml");
                    continue;
                }
                // languages have different numbers of plural forms
                boolean plural = entry.getKey().startsWith("plurals ");
                if (!plural && original.size() != entry.getValue().size())
                {
                    problems.add(where + ": wrong number of items");
                    continue;
                }
                for (int i = 0; i < entry.getValue().size(); i++)
                {
                    String wanted = plural ? original.get(0) : original.get(i);
                    if (!placeholders(wanted).equals(placeholders(entry.getValue().get(i))))
                    {
                        problems.add(where + ": other placeholders than in English");
                    }
                }
            }
        }
        assertEquals("", String.join("\n", problems));
    }

    @Test
    public void textsFitOnTheScreen() throws Exception
    {
        Map<String, List<String>> english = read(new File(RES, "values/strings.xml"));
        List<File> files = translations();
        files.add(new File(RES, "values/strings.xml"));
        List<String> problems = new ArrayList<>();
        for (File file : files)
        {
            for (Map.Entry<String, List<String>> entry : read(file).entrySet())
            {
                int max = maxWidth(entry.getKey(), english.get(entry.getKey()));
                for (String text : entry.getValue())
                {
                    if (width(text) > max)
                    {
                        problems.add(file.getParentFile().getName() + " " + entry.getKey()
                                + ": " + width(text) + ", allowed " + max + ": " + text);
                    }
                }
            }
        }
        assertEquals("", String.join("\n", problems));
    }

    @Test
    public void everyLanguageCanBeChosen() throws Exception
    {
        Map<String, List<String>> fixed = read(new File(RES, "values/donottranslate.xml"));
        List<String> tags = fixed.get("string-array language_tags");
        assertEquals(tags.size(), fixed.get("string-array language_names").size());
        assertEquals("the first entry is the language of the phone", "", tags.get(0));

        List<String> expected = new ArrayList<>();
        expected.add("");
        expected.add("en");
        for (File file : translations())
        {
            // folder "values-pt-rBR" is the language "pt-BR"
            String folder = file.getParentFile().getName();
            expected.add(folder.substring("values-".length()).replace("-r", "-"));
        }
        List<String> sorted = new ArrayList<>(tags);
        sorted.sort(null);
        expected.sort(null);
        assertEquals(expected, sorted);

        List<String> system = new ArrayList<>();
        system.add("");
        NodeList locales = DocumentBuilderFactory.newInstance().newDocumentBuilder()
                .parse(new File(RES, "xml/locales_config.xml")).getElementsByTagName("locale");
        for (int i = 0; i < locales.getLength(); i++)
        {
            system.add(((Element) locales.item(i)).getAttribute("android:name"));
        }
        assertEquals(tags, system);
    }

    @Test
    public void anUnknownLanguageMeansTheLanguageOfThePhone()
    {
        String[] tags = {"", "en", "pt-BR"};
        assertEquals(0, AppLanguage.indexOf(tags, ""));
        assertEquals(2, AppLanguage.indexOf(tags, "pt-BR"));
        assertEquals(0, AppLanguage.indexOf(tags, "xx"));
    }

    /** The largest allowed width, counted in normal letters. */
    private static int maxWidth(String name, List<String> english)
    {
        switch (name)
        {
            // two labels and two input fields share one line
            case "string set_interval_on":
            case "string set_interval_off":
                return 8;
            case "string set_night_start":
            case "string set_night_end":
                return 6;
            // two buttons share one line
            case "string btn_test":
            case "string btn_hide":
                return 16;
            case "string picker_all":
            case "string picker_none":
                return 20;
            // next to a list
            case "string picker_filter":
                return 12;
            // one line only
            case "string settings_search_hint":
            case "string picker_search_hint":
                return 30;
            case "string btn_auto_enable":
                return 70;
            default:
                break;
        }
        if (name.startsWith("string-array "))
        {
            return 36;
        }
        if (name.startsWith("string btn_") || name.startsWith("string log_"))
        {
            return 46;
        }
        boolean longText = name.endsWith("_sum") || name.endsWith("_explanation");
        if (!longText && name.startsWith("string sec_"))
        {
            return 40;
        }
        if (!longText && (name.startsWith("string set_") || name.startsWith("string lbl_")))
        {
            return 62;
        }
        // a longer text only makes the page longer, but not without a limit
        int longest = 0;
        if (english != null)
        {
            for (String text : english)
            {
                longest = Math.max(longest, text.length());
            }
        }
        return longest * 3 / 2 + 60;
    }

    /** Chinese, Japanese and Korean characters are twice as wide as letters. */
    private static int width(String text)
    {
        int width = 0;
        for (int i = 0; i < text.length(); i++)
        {
            char c = text.charAt(i);
            boolean wide = (c >= 0x1100 && c <= 0x11FF) || (c >= 0x2E80 && c <= 0xD7FF)
                    || (c >= 0xFF00 && c <= 0xFF60);
            if (wide)
            {
                width += 2;
            }
            else
            {
                width += 1;
            }
        }
        return width;
    }

    private static List<String> placeholders(String text)
    {
        List<String> found = new ArrayList<>();
        Matcher matcher = PLACEHOLDER.matcher(text);
        while (matcher.find())
        {
            found.add(matcher.group());
        }
        // another order in the sentence is fine
        found.sort(null);
        return found;
    }

    private static List<File> translations()
    {
        List<File> files = new ArrayList<>();
        File[] folders = RES.listFiles();
        assertTrue("not started in the app folder", folders != null);
        for (File folder : folders)
        {
            File file = new File(folder, "strings.xml");
            if (folder.getName().startsWith("values-") && file.isFile())
            {
                files.add(file);
            }
        }
        return files;
    }

    /** All texts of a file: "string name" or "string-array name" to its texts. */
    private static Map<String, List<String>> read(File file) throws Exception
    {
        Map<String, List<String>> result = new TreeMap<>();
        Element root = DocumentBuilderFactory.newInstance().newDocumentBuilder()
                .parse(file).getDocumentElement();
        NodeList nodes = root.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++)
        {
            Node node = nodes.item(i);
            if (!(node instanceof Element))
            {
                continue;
            }
            Element element = (Element) node;
            List<String> texts = new ArrayList<>();
            NodeList items = element.getElementsByTagName("item");
            for (int k = 0; k < items.getLength(); k++)
            {
                texts.add(plain(items.item(k).getTextContent()));
            }
            if (items.getLength() == 0)
            {
                texts.add(plain(element.getTextContent()));
            }
            result.put(element.getTagName() + " " + element.getAttribute("name"), texts);
        }
        return result;
    }

    /** Counts an escape such as \u2026 or \' as the one character it stands for. */
    private static String plain(String text)
    {
        return text.replaceAll("\\\\u[0-9a-fA-F]{4}", "x").replaceAll("\\\\(.)", "$1");
    }
}
