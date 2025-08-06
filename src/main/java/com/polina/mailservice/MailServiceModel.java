package com.polina.mailservice;

import java.util.logging.Level;
import java.util.logging.Logger;

public class MailServiceModel {
    public static void main(String[] args) {
        MailService spy = new Spy(Logger.getLogger(Class.class.getName()));
        MailService thief = new Thief(10);
        MailService inspector = new Inspector();
        MailService[] msArray = {spy, thief, inspector};
        MailMessage mail1 = new MailMessage("Romeo", "Juliet", "I love you!");
        MailMessage mail2 = new MailMessage("Austin Powers", "James Bond", "Big secret!");
        MailPackage mail3 = new MailPackage("Romeo", "Juliet", new Package("Flowers", 15));
        MailPackage mail4 = new MailPackage("Romeo", "Juliet", new Package("Flowers", 25));
        MailPackage mail5 = new MailPackage("Austin Powers", "James Bond", new Package("weapons", 5));

        UntrustworthyMailWorker umw = new UntrustworthyMailWorker(msArray);
        try {
            umw.processMail(mail1);
        } catch (RuntimeException re) {
            System.out.println(re.getMessage());
        }
        try {
            umw.processMail(mail2);
        } catch (RuntimeException re) {
            System.out.println(re.getMessage());
        }
        try {
            umw.processMail(mail3);
        } catch (RuntimeException re) {
            System.out.println(re.getMessage());
        }
        try {
            umw.processMail(mail4);
        } catch (RuntimeException re) {
            System.out.println(re.getMessage());
        }
        try {
            umw.processMail(mail5);
        } catch (RuntimeException re) {
            System.out.println(re.getMessage());
        }

        System.out.println("Thief have stolen $" + ((Thief)thief).getStolenValue() + "!");
    }


    /*
    Интерфейс: сущность, которую можно отправить по почте.
    У такой сущности можно получить от кого и кому направляется письмо.
    */
    public static interface Sendable {
        String getFrom();
        String getTo();
    }

    /*
    Абстрактный класс,который позволяет абстрагировать логику хранения
    источника и получателя письма в соответствующих полях класса.
    */
    public static abstract class AbstractSendable implements Sendable {

        protected final String from;
        protected final String to;

        public AbstractSendable(String from, String to) {
            this.from = from;
            this.to = to;
        }

        @Override
        public String getFrom() {
            return from;
        }

        @Override
        public String getTo() {
            return to;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;

            AbstractSendable that = (AbstractSendable) o;

            if (!from.equals(that.from)) return false;
            if (!to.equals(that.to)) return false;

            return true;
        }

    }


    /*
    Класс, который задает посылку. У посылки есть текстовое описание содержимого и целочисленная ценность.
    */
    public static class Package {
        private final String content;
        private final int price;

        public Package(String content, int price) {
            this.content = content;
            this.price = price;
        }

        public String getContent() {
            return content;
        }

        public int getPrice() {
            return price;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;

            Package aPackage = (Package) o;

            if (price != aPackage.price) return false;
            if (!content.equals(aPackage.content)) return false;

            return true;
        }
    }


    /*
    Письмо, у которого есть текст, который можно получить с помощью метода `getMessage`
    */
    public static class MailMessage extends AbstractSendable {

        private final String message;

        public MailMessage(String from, String to, String message) {
            super(from, to);
            this.message = message;
        }

        public String getMessage() {
            return message;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            if (!super.equals(o)) return false;

            MailMessage that = (MailMessage) o;

            if (message != null ? !message.equals(that.message) : that.message != null) return false;

            return true;
        }

    }


    /*
    Посылка, содержимое которой можно получить с помощью метода `getContent`
    */
    public static class MailPackage extends AbstractSendable {
        private final Package content;

        public MailPackage(String from, String to, Package content) {
            super(from, to);
            this.content = content;
        }

        public Package getContent() {
            return content;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            if (!super.equals(o)) return false;

            MailPackage that = (MailPackage) o;

            if (!content.equals(that.content)) return false;

            return true;
        }

    }


    /*
    Интерфейс, который задает класс, который может каким-либо образом обработать почтовый объект.
    */
    public static interface MailService {
        Sendable processMail(Sendable mail);
    }


    /*
    Класс, в котором скрыта логика настоящей почты
    */
    public static class RealMailService implements MailService {

        @Override
        public Sendable processMail(Sendable mail) {
            // Здесь описан код настоящей системы отправки почты.
            return mail;
        }
    }

    public static final String AUSTIN_POWERS = "Austin Powers";
    public static final String WEAPONS = "weapons";
    public static final String BANNED_SUBSTANCE = "banned substance";

    /*
    Класс, моделирующий ненадежного работника почты, который последовательно
    передает этот объект набору третьих лиц
    */
    public static class UntrustworthyMailWorker implements MailService {
        private MailService[] mailservice;
        RealMailService realMailService = new RealMailService();
        public UntrustworthyMailWorker(MailService[] mailservices) {
            mailservice = mailservices;
        }
        @Override
        public Sendable processMail(Sendable mail) {
            Sendable current = mail;
            for (int i = 0; i < (mailservice.length); i++) {
                current = mailservice[i].processMail(current);
            }
            return realMailService.processMail(current);
        }
        public RealMailService getRealMailService() {
            return realMailService;
        }
    }


    /*
     Шпион, который логгирует о всей почтовой переписке, которая проходит через его руки.
     */
    public static class Spy implements MailService {
        private final Logger LOGGER;
        public Spy(Logger LOGGER) {
            this.LOGGER = LOGGER;
        }
        @Override
        public Sendable processMail(Sendable mail) {
            if (mail instanceof MailMessage) {
                if (mail.getFrom().equals(AUSTIN_POWERS) || mail.getTo().equals(AUSTIN_POWERS)) {
                    LOGGER.log(Level.WARNING, "Detected target mail correspondence: from {0} to {1} \"{2}\"",
                            new String[]{mail.getFrom(), mail.getTo(), ((MailMessage) mail).getMessage()});
                }
                else {
                    LOGGER.log(Level.INFO, "Usual correspondence: from {0} to {1}", new String[]{mail.getFrom(), mail.getTo()});
                }
            }
            return mail;
        }
    }


    /*
    Вор, который ворует самые ценные посылки и игнорирует все остальное.
    */
    public static class Thief implements MailService {
        private int value;
        private int sum = 0;
        public Thief(int value) {
            this.value = value;
        }
        @Override
        public Sendable processMail(Sendable mail) {
            if (mail instanceof MailPackage) {
                Package mailpackage = ((MailPackage) mail).getContent();
                int price = mailpackage.getPrice();
                if (price >= value) {
                    String message = new String("stones instead of " + mailpackage.getContent());
                    Package fakePackage = new Package(message, 0);
                    MailPackage fakeMail = new MailPackage(mail.getFrom(), mail.getTo(), fakePackage);
                    sum = sum + price;
                    return fakeMail;
                }
            }
            return mail;
        }
        public int getStolenValue() {
            return sum;
        }
    }

    /*
    Инспектор, который следит за запрещенными и украденными посылками и бьет тревогу в виде исключения,
    если была обнаружена подобная посылка.
     */
    public static class Inspector implements MailService {
        @Override
        public Sendable processMail(Sendable mail) throws IllegalPackageException, StolenPackageException {
            if (mail instanceof MailPackage) {
                Package mailpackage = ((MailPackage) mail).getContent();
                String content = mailpackage.getContent();
                if (content.equals(WEAPONS) || content.equals(BANNED_SUBSTANCE)) {
                    throw new IllegalPackageException("Посылка с опасным содержимым!");
                }
                else if (content.contains("stones")) {
                    throw new StolenPackageException("Содержимое украдено!");
                }
            }
            return mail;
        }
    }

    public static class IllegalPackageException extends RuntimeException {
        public IllegalPackageException(String message) {
            super(message);
        }
        public IllegalPackageException() {
            super();
        }
    }

    public static class StolenPackageException extends RuntimeException {
        public StolenPackageException() {
            super();
        }
        public StolenPackageException(String message) {
            super(message);
        }
    }


}
