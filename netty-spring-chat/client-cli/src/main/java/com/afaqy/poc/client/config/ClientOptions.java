package com.afaqy.poc.client.config;

public record ClientOptions(String host, int port, String login) {

    public static ClientOptions parse(String[] args) {
        String host = "127.0.0.1";
        int port = 9090;
        String login = null;

        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            switch (arg) {
                case "--host" -> host = requireValue(args, ++i, "--host");
                case "--port" -> port = Integer.parseInt(requireValue(args, ++i, "--port"));
                case "--login" -> login = requireValue(args, ++i, "--login");
                case "--help" -> {
                    printUsageAndExit(0);
                }
                default -> throw new IllegalArgumentException("Unknown argument: " + arg);
            }
        }

        return new ClientOptions(host, port, login);
    }

    private static String requireValue(String[] args, int index, String option) {
        if (index >= args.length) {
            throw new IllegalArgumentException("Missing value for " + option);
        }
        return args[index];
    }

    private static void printUsageAndExit(int code) {
        System.out.println("Usage: ClientCliApplication [--host HOST] [--port PORT] [--login USERNAME]");
        System.exit(code);
    }
}
