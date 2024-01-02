package fr.theobosse.shotcave.api.object.collectible;

public enum CollectMethod {
    INSTANT,
    RIGHT_CLICK {
        @Override
        public boolean isRightClick() {
            return true;
        }
    },
    SNEAK {
        @Override
        public boolean isSneak() {
            return true;
        }
    },
    SNEAK_OR_CLICK {
        @Override
        public boolean isRightClick() {
            return true;
        }
        @Override
        public boolean isSneak() {
            return true;
        }
    },
    SHOP {
        @Override
        public boolean isShop() {
            return true;
        }
    };

    public boolean isRightClick() {
        return false;
    }
    public boolean isSneak() {
        return false;
    }
    public boolean isShop() {
        return false;
    }
}
