import { ThemeProvider, CssBaseline } from '@mui/material';

import theme from './theme/theme';
import Header from './components/Header';
import Warehouse from './pages/Warehouse';

export default function App() {
    return (
        <ThemeProvider theme={theme}>
            <CssBaseline />
            <Header />
            <Warehouse />
        </ThemeProvider>
    );
}