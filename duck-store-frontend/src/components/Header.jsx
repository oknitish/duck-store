import { AppBar, Toolbar, Typography, Box } from '@mui/material';
import WarehouseIcon from '@mui/icons-material/Warehouse';

export default function Header() {
    return (
        <AppBar position="static" elevation={0}>
            <Toolbar sx={{ minHeight: 72, gap: 2 }}>
                <WarehouseIcon sx={{ color: 'secondary.main', fontSize: 32 }} />

                <Typography variant="h5" fontWeight={700}>
                    My Duck Store
                </Typography>

                <Box sx={{ flexGrow: 1 }} />

                <Typography variant="body1">
                    Warehouse
                </Typography>
            </Toolbar>
        </AppBar>
    );
}