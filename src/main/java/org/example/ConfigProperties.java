package org.example;

import java.util.List;


public class ConfigProperties {
    private List<String> regexps;
    private List<String> exactCases;
    private List<String> startFroms;

    public List<String> getRegexps() {
        return regexps;
    }

    public void setRegexps(List<String> regexps) {
        this.regexps = regexps;
    }

    public List<String> getExactCases() {
        return exactCases;
    }

    public void setExactCases(List<String> exactCases) {
        this.exactCases = exactCases;
    }

    public List<String> getStartFroms() {
        return startFroms;
    }

    public void setStartFroms(List<String> startFroms) {
        this.startFroms = startFroms;
    }
}
